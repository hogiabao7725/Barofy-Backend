package com.hogiabao7725.barofy.service.impl;

import com.hogiabao7725.barofy.config.properties.StripeProperties;
import com.hogiabao7725.barofy.exception.AppException;
import com.hogiabao7725.barofy.exception.ErrorCode;
import com.hogiabao7725.barofy.service.OrderPaymentHandler;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class StripeWebhookServiceImplTest {

    @Mock
    private StripeProperties stripeProperties;

    @Mock
    private OrderPaymentHandler orderPaymentHandler;

    @InjectMocks
    private StripeWebhookServiceImpl stripeWebhookService;

    private static final String WEBHOOK_SECRET = "whsec_test_secret_1234567890abcdef";

    @Nested
    @DisplayName("Signature verification & error handling")
    class SignatureValidationTests {

        @Test
        @DisplayName("Should throw PAYMENT_WEBHOOK_SIGNATURE_INVALID when Stripe-Signature header is null")
        void shouldThrowExceptionWhenSignatureHeaderIsNull() {
            assertThatThrownBy(() -> stripeWebhookService.handleWebhook("{}", null))
                    .isInstanceOf(AppException.class)
                    .satisfies(ex -> {
                        AppException appEx = (AppException) ex;
                        assert appEx.getErrorCode() == ErrorCode.PAYMENT_WEBHOOK_SIGNATURE_INVALID;
                    });
        }

        @Test
        @DisplayName("Should throw PAYMENT_WEBHOOK_SIGNATURE_INVALID when Stripe-Signature header is blank")
        void shouldThrowExceptionWhenSignatureHeaderIsBlank() {
            assertThatThrownBy(() -> stripeWebhookService.handleWebhook("{}", "   "))
                    .isInstanceOf(AppException.class)
                    .satisfies(ex -> {
                        AppException appEx = (AppException) ex;
                        assert appEx.getErrorCode() == ErrorCode.PAYMENT_WEBHOOK_SIGNATURE_INVALID;
                    });
        }

        @Test
        @DisplayName("Should throw PAYMENT_WEBHOOK_SIGNATURE_INVALID when signature hash is invalid")
        void shouldThrowExceptionWhenSignatureIsInvalid() {
            when(stripeProperties.webhookSecret()).thenReturn(WEBHOOK_SECRET);

            String fakeSig = "t=" + Instant.now().getEpochSecond() + ",v1=invalid_signature_hash";

            assertThatThrownBy(() -> stripeWebhookService.handleWebhook("{}", fakeSig))
                    .isInstanceOf(AppException.class)
                    .satisfies(ex -> {
                        AppException appEx = (AppException) ex;
                        assert appEx.getErrorCode() == ErrorCode.PAYMENT_WEBHOOK_SIGNATURE_INVALID;
                    });
        }
    }

    @Nested
    @DisplayName("Event dispatching")
    class EventDispatchingTests {

        @Test
        @DisplayName("Should successfully verify and process payment_intent.succeeded event")
        void shouldProcessPaymentIntentSucceeded() throws Exception {
            when(stripeProperties.webhookSecret()).thenReturn(WEBHOOK_SECRET);

            long timestamp = Instant.now().getEpochSecond();
            String payload = """
                    {
                      "id": "evt_test_123",
                      "object": "event",
                      "api_version": "2024-06-20",
                      "type": "payment_intent.succeeded",
                      "data": {
                        "object": {
                          "id": "pi_test_abc123",
                          "object": "payment_intent",
                          "amount": 250000,
                          "currency": "vnd",
                          "metadata": {
                            "order_id": "019485af-863a-796d-8b01-57d42cf3bfa7"
                          }
                        }
                      }
                    }
                    """;

            String signature = generateStripeSignature(payload, WEBHOOK_SECRET, timestamp);

            assertThatCode(() -> stripeWebhookService.handleWebhook(payload, signature))
                    .doesNotThrowAnyException();

            verify(orderPaymentHandler).onPaymentSuccess(
                    UUID.fromString("019485af-863a-796d-8b01-57d42cf3bfa7")
            );
        }

        @Test
        @DisplayName("Should successfully verify and process payment_intent.payment_failed event")
        void shouldProcessPaymentIntentFailed() throws Exception {
            when(stripeProperties.webhookSecret()).thenReturn(WEBHOOK_SECRET);

            long timestamp = Instant.now().getEpochSecond();
            String payload = """
                    {
                      "id": "evt_test_456",
                      "object": "event",
                      "api_version": "2024-06-20",
                      "type": "payment_intent.payment_failed",
                      "data": {
                        "object": {
                          "id": "pi_test_def456",
                          "object": "payment_intent",
                          "amount": 250000,
                          "currency": "vnd",
                          "last_payment_error": {
                            "message": "Your card has insufficient funds."
                          },
                          "metadata": {
                            "order_id": "019485af-863a-796d-8b01-57d42cf3bfa7"
                          }
                        }
                      }
                    }
                    """;

            String signature = generateStripeSignature(payload, WEBHOOK_SECRET, timestamp);

            assertThatCode(() -> stripeWebhookService.handleWebhook(payload, signature))
                    .doesNotThrowAnyException();

            verify(orderPaymentHandler).onPaymentFailure(
                    UUID.fromString("019485af-863a-796d-8b01-57d42cf3bfa7"),
                    "Your card has insufficient funds."
            );
        }

        @Test
        @DisplayName("Should successfully verify and process payment_intent.canceled event")
        void shouldProcessPaymentIntentCanceled() throws Exception {
            when(stripeProperties.webhookSecret()).thenReturn(WEBHOOK_SECRET);

            long timestamp = Instant.now().getEpochSecond();
            String payload = """
                    {
                      "id": "evt_test_789",
                      "object": "event",
                      "api_version": "2024-06-20",
                      "type": "payment_intent.canceled",
                      "data": {
                        "object": {
                          "id": "pi_test_cancel123",
                          "object": "payment_intent",
                          "cancellation_reason": "abandoned",
                          "metadata": {
                            "order_id": "019485af-863a-796d-8b01-57d42cf3bfa7"
                          }
                        }
                      }
                    }
                    """;

            String signature = generateStripeSignature(payload, WEBHOOK_SECRET, timestamp);

            assertThatCode(() -> stripeWebhookService.handleWebhook(payload, signature))
                    .doesNotThrowAnyException();

            verify(orderPaymentHandler).onPaymentCancelled(
                    UUID.fromString("019485af-863a-796d-8b01-57d42cf3bfa7"),
                    "abandoned"
            );
        }

        @Test
        @DisplayName("Should successfully verify and process charge.refunded event")
        void shouldProcessChargeRefunded() throws Exception {
            when(stripeProperties.webhookSecret()).thenReturn(WEBHOOK_SECRET);

            long timestamp = Instant.now().getEpochSecond();
            String payload = """
                    {
                      "id": "evt_test_refund",
                      "object": "event",
                      "api_version": "2024-06-20",
                      "type": "charge.refunded",
                      "data": {
                        "object": {
                          "id": "ch_test_123",
                          "object": "charge",
                          "payment_intent": "pi_test_refund123",
                          "amount_refunded": 250000
                        }
                      }
                    }
                    """;

            String signature = generateStripeSignature(payload, WEBHOOK_SECRET, timestamp);

            assertThatCode(() -> stripeWebhookService.handleWebhook(payload, signature))
                    .doesNotThrowAnyException();

            verify(orderPaymentHandler).onChargeRefunded("pi_test_refund123", 250000L);
        }

        @Test
        @DisplayName("Should ignore unhandled Stripe event type gracefully without throwing")
        void shouldIgnoreUnhandledEventGracefully() throws Exception {
            when(stripeProperties.webhookSecret()).thenReturn(WEBHOOK_SECRET);

            long timestamp = Instant.now().getEpochSecond();
            String payload = """
                    {
                      "id": "evt_test_unhandled",
                      "object": "event",
                      "api_version": "2024-06-20",
                      "type": "customer.created",
                      "data": {
                        "object": {
                          "id": "cus_test_123",
                          "object": "customer"
                        }
                      }
                    }
                    """;

            String signature = generateStripeSignature(payload, WEBHOOK_SECRET, timestamp);

            assertThatCode(() -> stripeWebhookService.handleWebhook(payload, signature))
                    .doesNotThrowAnyException();

            verifyNoInteractions(orderPaymentHandler);
        }
    }

    private String generateStripeSignature(String payload, String secret, long timestamp) throws Exception {
        String signedPayload = timestamp + "." + payload;
        Mac hmac = Mac.getInstance("HmacSHA256");
        hmac.init(new SecretKeySpec(secret.getBytes(StandardCharsets.UTF_8), "HmacSHA256"));
        byte[] hash = hmac.doFinal(signedPayload.getBytes(StandardCharsets.UTF_8));
        StringBuilder hex = new StringBuilder();
        for (byte b : hash) {
            hex.append(String.format("%02x", b));
        }
        return "t=" + timestamp + ",v1=" + hex;
    }
}
