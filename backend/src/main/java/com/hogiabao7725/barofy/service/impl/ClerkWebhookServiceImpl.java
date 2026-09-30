package com.hogiabao7725.barofy.service.impl;

import com.hogiabao7725.barofy.config.properties.AppProperties;
import com.hogiabao7725.barofy.dto.webhook.ClerkUserEvent;
import com.hogiabao7725.barofy.entity.User;
import com.hogiabao7725.barofy.enums.UserRole;
import com.hogiabao7725.barofy.exception.AppException;
import com.hogiabao7725.barofy.exception.ErrorCode;
import com.hogiabao7725.barofy.service.CartService;
import com.hogiabao7725.barofy.service.ClerkWebHookService;
import com.hogiabao7725.barofy.service.UserService;
import com.svix.Webhook;
import com.svix.exceptions.EmptyWebhookSecretException;
import com.svix.exceptions.WebhookVerificationException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tools.jackson.core.JacksonException;
import tools.jackson.databind.ObjectMapper;

import java.net.http.HttpHeaders;
import java.util.*;

@Service
@RequiredArgsConstructor
@Slf4j
public class ClerkWebhookServiceImpl implements ClerkWebHookService {

    private static final String EVENT_USER_CREATED = "user.created";
    private static final String EVENT_USER_UPDATED = "user.updated";
    private static final String EVENT_USER_DELETED = "user.deleted";

    private final AppProperties appProperties;
    private final UserService userService;
    private final CartService cartService;
    private final ObjectMapper objectMapper;

    @Override
    @Transactional
    public void handleClerkWebhook(
            String payload,
            String svixId,
            String svixTimestamp,
            String svixSignature
    ) {
        verifySignature(payload, svixId, svixTimestamp, svixSignature);

        ClerkUserEvent event = parseEvent(payload);

        log.info("Processing Clerk webhook: type={}", event.type());
        switch (event.type()) {
            case EVENT_USER_CREATED, EVENT_USER_UPDATED -> syncUser(event.data());
            case EVENT_USER_DELETED -> deleteUser(event.data().id());
            default -> log.debug("Ignoring unsupported Clerk event: {}", event.type());
        }
    }

    private void verifySignature(
            String payload,
            String svixId,
            String svixTimestamp,
            String svixSignature
    ) {
        try {
            Map<String, List<String>> headerMap = new HashMap<>();
            headerMap.put(SVIX_ID_HEADER, Collections.singletonList(svixId));
            headerMap.put(SVIX_TIMESTAMP_HEADER, Collections.singletonList(svixTimestamp));
            headerMap.put(SVIX_SIGNATURE_HEADER, Collections.singletonList(svixSignature));

            HttpHeaders headers = HttpHeaders.of(headerMap, (k, v) -> true);

            new Webhook(appProperties.clerk().webhookSecret()).verify(payload, headers);
        } catch (EmptyWebhookSecretException ex) {
            log.error("Clerk webhook secret is missing or empty in configuration");
            throw new AppException(ErrorCode.INTERNAL_SERVER_ERROR);

        } catch (WebhookVerificationException ex) {
            log.warn("Invalid Clerk webhook signature: {}", ex.getMessage());
            throw new AppException(ErrorCode.WEBHOOK_CLERK_INVALID_SIGNATURE);
        }
    }

    private ClerkUserEvent parseEvent(String payload) {
        try {
            return objectMapper.readValue(payload, ClerkUserEvent.class);
        } catch (JacksonException e) {
            log.warn("Invalid Clerk webhook payload");
            throw new AppException(ErrorCode.WEBHOOK_CLERK_INVALID_PAYLOAD);
        }
    }

    private void syncUser(ClerkUserEvent.Data data) {
        String email = data.extractPrimaryEmail();
        if (email == null) {
            throw new AppException(ErrorCode.WEBHOOK_CLERK_INVALID_PAYLOAD);
        }

        Optional<User> existingUserOpt = userService.findByClerkId(data.id());
        if (existingUserOpt.isPresent()) {
            User existingUser = existingUserOpt.get();
            updateUser(existingUser, data, email);
            userService.save(existingUser);
        } else {
            User newUser = buildUser(data, email);
            User savedUser = userService.save(newUser);
            cartService.createCartForUser(savedUser);
        }
        log.info("Synchronized user: clerkId={}", data.id());
    }

    private User buildUser(ClerkUserEvent.Data data, String email) {
        return User.builder()
                .clerkId(data.id())
                .email(email)
                .name(data.buildFullName())
                .imageUrl(data.imageUrl())
                .role(resolveRole(email))
                .build();
    }

    private void updateUser(User user, ClerkUserEvent.Data data, String email) {
        user.setEmail(email);
        user.setName(data.buildFullName());
        user.setImageUrl(data.imageUrl());
    }

    private void deleteUser(String clerkId) {
        userService.findByClerkId(clerkId).ifPresentOrElse(
                user -> {
                    cartService.deleteByUserId(user.getId());
                    userService.delete(user);
                },
                () -> log.debug("User already absent, skipping delete: clerkId={}", clerkId)
        );
    }

    private UserRole resolveRole(String email) {
        String adminEmail = appProperties.admin().email();
        return adminEmail.equalsIgnoreCase(email) ? UserRole.ROLE_ADMIN : UserRole.ROLE_CUSTOMER;
    }
}
