package com.hogiabao7725.barofy.service.impl;

import com.hogiabao7725.barofy.config.properties.AppProperties;
import com.hogiabao7725.barofy.entity.User;
import com.hogiabao7725.barofy.enums.UserRole;
import com.hogiabao7725.barofy.exception.AppException;
import com.hogiabao7725.barofy.exception.ErrorCode;
import com.hogiabao7725.barofy.service.CartService;
import com.hogiabao7725.barofy.service.UserService;
import com.svix.Webhook;
import com.svix.exceptions.WebhookSigningException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import tools.jackson.databind.ObjectMapper;

import java.time.Instant;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ClerkWebhookServiceImplTest {

    private static final String TEST_SECRET = "whsec_MfKQ9r8GKYqrTwjUPD8ILPZIo2LaLaSw";
    private static final String ADMIN_EMAIL = "admin@barofy.com";

    @Mock
    private AppProperties appProperties;

    @Mock
    private UserService userService;

    @Mock
    private CartService cartService;

    private final ObjectMapper objectMapper = new ObjectMapper();

    private ClerkWebhookServiceImpl clerkWebhookService;
    private Webhook testWebhook;

    @BeforeEach
    void setUp() throws Exception {
        testWebhook = new Webhook(TEST_SECRET);

        AppProperties.Clerk clerkMock = new AppProperties.Clerk(TEST_SECRET);
        AppProperties.Admin adminMock = new AppProperties.Admin(ADMIN_EMAIL);

        lenient().when(appProperties.clerk()).thenReturn(clerkMock);
        lenient().when(appProperties.admin()).thenReturn(adminMock);
        lenient().when(userService.save(any(User.class))).thenAnswer(invocation -> invocation.getArgument(0));

        clerkWebhookService = new ClerkWebhookServiceImpl(appProperties, userService, cartService, objectMapper);
    }

    private String createValidSignature(String msgId, long timestamp, String payload) {
        try {
            return testWebhook.sign(msgId, timestamp, payload);
        } catch (WebhookSigningException e) {
            throw new RuntimeException(e);
        }
    }

    // --- Test Cases ---

    @Test
    void handleClerkWebhook_shouldThrowAppException_whenSignatureIsInvalid() {
        // Arrange
        String payload = """
                {"type": "user.created", "data": {"id": "user_123"}}
                """;
        String svixId = "msg_01";
        String svixTimestamp = String.valueOf(Instant.now().getEpochSecond());
        String invalidSignature = "v1,invalidsignature123";

        // Act & Assert
        assertThatThrownBy(() -> clerkWebhookService.handleClerkWebhook(payload, svixId, svixTimestamp, invalidSignature))
                .isInstanceOf(AppException.class)
                .extracting("errorCode")
                .isEqualTo(ErrorCode.WEBHOOK_CLERK_INVALID_SIGNATURE);

        verifyNoInteractions(userService);
    }

    @Test
    void handleClerkWebhook_shouldThrowAppException_whenPayloadIsInvalidJson() {
        // Arrange
        String invalidPayload = "not-a-valid-json";
        String svixId = "msg_02";
        long timestamp = Instant.now().getEpochSecond();
        String svixTimestamp = String.valueOf(timestamp);
        String validSignature = createValidSignature(svixId, timestamp, invalidPayload);

        // Act & Assert
        assertThatThrownBy(() -> clerkWebhookService.handleClerkWebhook(invalidPayload, svixId, svixTimestamp, validSignature))
                .isInstanceOf(AppException.class)
                .extracting("errorCode")
                .isEqualTo(ErrorCode.WEBHOOK_CLERK_INVALID_PAYLOAD);

        verifyNoInteractions(userService);
    }

    @Test
    void handleClerkWebhook_shouldCreateCustomerUser_whenUserCreatedEventReceivedAndUserDoesNotExist() {
        // Arrange
        String payload = """
                {
                    "type": "user.created",
                    "data": {
                        "id": "user_customer_1",
                        "first_name": "Bao",
                        "last_name": "Ho",
                        "image_url": "https://img.clerk.com/avatar.png",
                        "primary_email_address_id": "email_1",
                        "email_addresses": [
                            {
                                "id": "email_1",
                                "email_address": "customer@barofy.com"
                            }
                        ]
                    }
                }
                """;
        String svixId = "msg_03";
        long timestamp = Instant.now().getEpochSecond();
        String svixTimestamp = String.valueOf(timestamp);
        String svixSignature = createValidSignature(svixId, timestamp, payload);

        when(userService.findByClerkId("user_customer_1")).thenReturn(Optional.empty());

        // Act
        clerkWebhookService.handleClerkWebhook(payload, svixId, svixTimestamp, svixSignature);

        // Assert
        ArgumentCaptor<User> userCaptor = ArgumentCaptor.forClass(User.class);
        verify(userService).findByClerkId("user_customer_1");
        verify(userService).save(userCaptor.capture());

        User savedUser = userCaptor.getValue();
        assertThat(savedUser).isNotNull();
        assertThat(savedUser.getClerkId()).isEqualTo("user_customer_1");
        assertThat(savedUser.getEmail()).isEqualTo("customer@barofy.com");
        assertThat(savedUser.getName()).isEqualTo("Bao Ho");
        assertThat(savedUser.getImageUrl()).isEqualTo("https://img.clerk.com/avatar.png");
        assertThat(savedUser.getRole()).isEqualTo(UserRole.ROLE_CUSTOMER);

        verify(cartService).createCartForUser(savedUser);
    }

    @Test
    void handleClerkWebhook_shouldCreateAdminUser_whenUserCreatedEventReceivedAndEmailMatchesAdminEmail() {
        // Arrange
        String payload = """
                {
                    "type": "user.created",
                    "data": {
                        "id": "user_admin_1",
                        "first_name": "Admin",
                        "last_name": "Boss",
                        "image_url": "https://img.clerk.com/admin.png",
                        "primary_email_address_id": "email_admin",
                        "email_addresses": [
                            {
                                "id": "email_admin",
                                "email_address": "admin@barofy.com"
                            }
                        ]
                    }
                }
                """;
        String svixId = "msg_04";
        long timestamp = Instant.now().getEpochSecond();
        String svixTimestamp = String.valueOf(timestamp);
        String svixSignature = createValidSignature(svixId, timestamp, payload);

        when(userService.findByClerkId("user_admin_1")).thenReturn(Optional.empty());

        // Act
        clerkWebhookService.handleClerkWebhook(payload, svixId, svixTimestamp, svixSignature);

        // Assert
        ArgumentCaptor<User> userCaptor = ArgumentCaptor.forClass(User.class);
        verify(userService).findByClerkId("user_admin_1");
        verify(userService).save(userCaptor.capture());

        User savedUser = userCaptor.getValue();
        assertThat(savedUser).isNotNull();
        assertThat(savedUser.getClerkId()).isEqualTo("user_admin_1");
        assertThat(savedUser.getEmail()).isEqualTo(ADMIN_EMAIL);
        assertThat(savedUser.getRole()).isEqualTo(UserRole.ROLE_ADMIN);

        verify(cartService).createCartForUser(savedUser);
    }

    @Test
    void handleClerkWebhook_shouldUpdateExistingUser_whenUserUpdatedEventReceivedAndUserExists() {
        // Arrange
        User existingUser = User.builder()
                .id(UUID.randomUUID())
                .clerkId("user_customer_1")
                .email("old_email@barofy.com")
                .name("Old Name")
                .imageUrl("https://img.clerk.com/old.png")
                .role(UserRole.ROLE_CUSTOMER)
                .build();

        String payload = """
                {
                    "type": "user.updated",
                    "data": {
                        "id": "user_customer_1",
                        "first_name": "Updated",
                        "last_name": "Name",
                        "image_url": "https://img.clerk.com/new.png",
                        "primary_email_address_id": "email_new",
                        "email_addresses": [
                            {
                                "id": "email_new",
                                "email_address": "updated_email@barofy.com"
                            }
                        ]
                    }
                }
                """;
        String svixId = "msg_05";
        long timestamp = Instant.now().getEpochSecond();
        String svixTimestamp = String.valueOf(timestamp);
        String svixSignature = createValidSignature(svixId, timestamp, payload);

        when(userService.findByClerkId("user_customer_1")).thenReturn(Optional.of(existingUser));

        // Act
        clerkWebhookService.handleClerkWebhook(payload, svixId, svixTimestamp, svixSignature);

        // Assert
        verify(userService).findByClerkId("user_customer_1");
        verify(userService).save(existingUser);
        verify(cartService, never()).createCartForUser(any());

        assertThat(existingUser.getEmail()).isEqualTo("updated_email@barofy.com");
        assertThat(existingUser.getName()).isEqualTo("Updated Name");
        assertThat(existingUser.getImageUrl()).isEqualTo("https://img.clerk.com/new.png");
        assertThat(existingUser.getRole()).isEqualTo(UserRole.ROLE_CUSTOMER);
    }

    @Test
    void handleClerkWebhook_shouldDeleteUser_whenUserDeletedEventReceived() {
        // Arrange
        String clerkId = "user_to_delete";
        String payload = """
                {
                    "type": "user.deleted",
                    "data": {
                        "id": "user_to_delete",
                        "deleted": true
                    }
                }
                """;
        String svixId = "msg_06";
        long timestamp = Instant.now().getEpochSecond();
        String svixTimestamp = String.valueOf(timestamp);
        String svixSignature = createValidSignature(svixId, timestamp, payload);
        UUID userId = UUID.randomUUID();
        User userToDelete = User.builder().id(userId).clerkId(clerkId).build();

        when(userService.findByClerkId(clerkId)).thenReturn(Optional.of(userToDelete));

        // Act
        clerkWebhookService.handleClerkWebhook(payload, svixId, svixTimestamp, svixSignature);

        // Assert
        verify(userService).findByClerkId(clerkId);
        verify(cartService).deleteByUserId(userId);
        verify(userService).delete(userToDelete);
        verify(userService, never()).save(any());
    }

    @Test
    void handleClerkWebhook_shouldDoNothing_whenUserDeletedEventReceivedAndUserAbsent() {
        // Arrange
        String clerkId = "user_already_deleted";
        String payload = """
                {
                    "type": "user.deleted",
                    "data": {
                        "id": "user_already_deleted",
                        "deleted": true
                    }
                }
                """;
        String svixId = "msg_06_absent";
        long timestamp = Instant.now().getEpochSecond();
        String svixTimestamp = String.valueOf(timestamp);
        String svixSignature = createValidSignature(svixId, timestamp, payload);

        when(userService.findByClerkId(clerkId)).thenReturn(Optional.empty());

        // Act
        clerkWebhookService.handleClerkWebhook(payload, svixId, svixTimestamp, svixSignature);

        // Assert
        verify(userService).findByClerkId(clerkId);
        verify(cartService, never()).deleteByUserId(any());
        verify(userService, never()).delete(any());
    }

    @Test
    void handleClerkWebhook_shouldIgnoreEvent_whenEventTypeIsUnsupported() {
        // Arrange
        String payload = """
                {
                    "type": "session.created",
                    "data": {
                        "id": "sess_123"
                    }
                }
                """;
        String svixId = "msg_07";
        long timestamp = Instant.now().getEpochSecond();
        String svixTimestamp = String.valueOf(timestamp);
        String svixSignature = createValidSignature(svixId, timestamp, payload);

        // Act
        clerkWebhookService.handleClerkWebhook(payload, svixId, svixTimestamp, svixSignature);

        // Assert
        verifyNoInteractions(userService);
    }
}
