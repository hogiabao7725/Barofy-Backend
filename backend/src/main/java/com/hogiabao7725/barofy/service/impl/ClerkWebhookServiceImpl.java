package com.hogiabao7725.barofy.service.impl;

import com.hogiabao7725.barofy.config.properties.AppProperties;
import com.hogiabao7725.barofy.dto.webhook.ClerkUserEvent;
import com.hogiabao7725.barofy.entity.User;
import com.hogiabao7725.barofy.enums.UserRole;
import com.hogiabao7725.barofy.exception.AppException;
import com.hogiabao7725.barofy.exception.ErrorCode;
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

        User user = userService.findByClerkId(data.id())
                .map(existing -> updateUser(existing, data, email))
                .orElseGet(() -> createUser(data, email));

        userService.save(user);
        log.info("Synchronized user: clerkId={}", data.id());
    }

    private User createUser(ClerkUserEvent.Data data, String email) {
        return User.builder()
                .clerkId(data.id())
                .email(email)
                .name(data.buildFullName())
                .imageUrl(data.imageUrl())
                .role(resolveRole(email))
                .build();
    }

    private User updateUser(User user, ClerkUserEvent.Data data, String email) {
        user.setEmail(email);
        user.setName(data.buildFullName());
        user.setImageUrl(data.imageUrl());
        return user;
    }

    private void deleteUser(String clerkId) {
        long deleted = userService.deleteByClerkId(clerkId);

        if (deleted > 0) {
            log.info("Deleted user: clerkId={}", clerkId);
        } else {
            log.debug("User already absent: clerkId={}", clerkId);
        }
    }

    private UserRole resolveRole(String email) {
        String adminEmail = appProperties.admin().email();
        return adminEmail.equalsIgnoreCase(email) ? UserRole.ROLE_ADMIN : UserRole.ROLE_CUSTOMER;
    }
}
