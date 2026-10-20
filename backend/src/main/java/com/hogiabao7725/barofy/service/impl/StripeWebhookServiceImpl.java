package com.hogiabao7725.barofy.service.impl;

import com.hogiabao7725.barofy.config.properties.StripeProperties;
import com.hogiabao7725.barofy.exception.AppException;
import com.hogiabao7725.barofy.exception.ErrorCode;
import com.hogiabao7725.barofy.service.OrderPaymentHandler;
import com.hogiabao7725.barofy.service.StripeWebhookService;
import com.stripe.exception.EventDataObjectDeserializationException;
import com.stripe.exception.SignatureVerificationException;
import com.stripe.model.*;
import com.stripe.net.Webhook;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.Map;
import java.util.Optional;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class StripeWebhookServiceImpl implements StripeWebhookService {

    private static final String EVENT_PAYMENT_SUCCEEDED = "payment_intent.succeeded";
    private static final String EVENT_PAYMENT_FAILED = "payment_intent.payment_failed";
    private static final String EVENT_PAYMENT_CANCELED = "payment_intent.canceled";
    private static final String EVENT_CHARGE_REFUNDED = "charge.refunded";
    private static final String METADATA_ORDER_ID = "order_id";

    private final StripeProperties stripeProperties;
    private final OrderPaymentHandler orderPaymentHandler;

    @Override
    public void handleWebhook(String payload, String sigHeader) {
        validateSignatureHeader(sigHeader);

        Event stripeEvent = verifyConstructEvent(payload, sigHeader);
        log.info("Processing Stripe webhook event [id: {}, type: {}]", stripeEvent.getId(), stripeEvent.getType());

        processEventPayload(stripeEvent);
    }

    private void validateSignatureHeader(String sigHeader) {
        if (!StringUtils.hasText(sigHeader)) {
            log.warn("Missing 'Stripe-Signature' header in incoming webhook request");
            throw new AppException(ErrorCode.PAYMENT_WEBHOOK_SIGNATURE_INVALID);
        }
    }

    private Event verifyConstructEvent(String payload, String sigHeader) {
        try {
            return Webhook.constructEvent(payload, sigHeader, stripeProperties.webhookSecret());
        } catch (SignatureVerificationException ex) {
            log.warn("Invalid Stripe signature verification: {}", ex.getMessage());
            throw new AppException(ErrorCode.PAYMENT_WEBHOOK_SIGNATURE_INVALID);
        } catch (Exception ex) {
            log.warn("Failed to construct Stripe event from payload: {}", ex.getMessage());
            throw new AppException(ErrorCode.PAYMENT_WEBHOOK_PAYLOAD_INVALID);
        }
    }

    // Safely extract Stripe objects
    private void processEventPayload(Event event) {
        StripeObject stripeObject = extractStripeObject(event);
        if (stripeObject == null) {
            log.warn("Extracted StripeObject is null for event [id: {}, type: {}]", event.getId(), event.getType());
            return;
        }

        switch (event.getType()) {
            case EVENT_PAYMENT_SUCCEEDED -> handlePaymentSuccess((PaymentIntent) stripeObject);
            case EVENT_PAYMENT_FAILED -> handlePaymentFailure((PaymentIntent) stripeObject);
            case EVENT_PAYMENT_CANCELED -> handlePaymentCancellation((PaymentIntent) stripeObject);
            case EVENT_CHARGE_REFUNDED -> handleChargeRefund((Charge) stripeObject);
            default -> log.debug("Ignored Stripe event type: {} as it is not handled by the system.", event.getType());
        }
    }

    private StripeObject extractStripeObject(Event event) {
        EventDataObjectDeserializer deserializer = event.getDataObjectDeserializer();
        if (deserializer.getObject().isPresent()) {
            return deserializer.getObject().get();
        }

        try {
            log.warn("API Version Mismatch detected for event [id: {}]. Fallback to unsafe deserialization.", event.getId());
            return deserializer.deserializeUnsafe();
        } catch (EventDataObjectDeserializationException e) {
            log.error("Could not parse inner object for event [id: {}]: {}", event.getId(), e.getMessage());
            throw new AppException(ErrorCode.PAYMENT_WEBHOOK_PAYLOAD_INVALID);
        }
    }

    private void handlePaymentSuccess(PaymentIntent paymentIntent) {
        extractOrderId(paymentIntent).ifPresent(orderId -> {
            log.info("Payment Succeeded -> [PaymentIntentId={}, OrderId={}, Amount={} {}]",
                    paymentIntent.getId(), orderId, paymentIntent.getAmount(), paymentIntent.getCurrency());

            orderPaymentHandler.onPaymentSuccess(orderId);
        });
    }

    private void handlePaymentFailure(PaymentIntent paymentIntent) {
        extractOrderId(paymentIntent).ifPresent(orderId -> {
            String failureReason = Optional.ofNullable(paymentIntent.getLastPaymentError())
                    .map(StripeError::getMessage)
                    .orElse("Unknown reason");
            log.warn("Payment Failed -> [PaymentIntentId={}, OrderId={}, Reason={}]",
                    paymentIntent.getId(), orderId, failureReason);

            orderPaymentHandler.onPaymentFailure(orderId, failureReason);
        });
    }

    private void handlePaymentCancellation(PaymentIntent paymentIntent) {
        extractOrderId(paymentIntent).ifPresent(orderId -> {
            String reason = Optional.ofNullable(paymentIntent.getCancellationReason())
                    .orElse("PaymentIntent cancelled");
            log.info("Payment Canceled -> [PaymentIntentId={}, OrderId={}, Reason={}]",
                    paymentIntent.getId(), orderId, reason);

            orderPaymentHandler.onPaymentCancelled(orderId, reason);
        });
    }

    private void handleChargeRefund(Charge charge) {
        String paymentIntentId = charge.getPaymentIntent();
        if (!StringUtils.hasText(paymentIntentId)) {
            log.warn("Refunded Charge [id={}] does not contain a PaymentIntent ID. Ignoring.", charge.getId());
            return;
        }

        long amountRefunded = charge.getAmountRefunded() != null ? charge.getAmountRefunded() : 0L;
        log.info("Charge Refunded -> [ChargeId={}, PaymentIntentId={}, AmountRefunded={}]",
                charge.getId(), paymentIntentId, amountRefunded);

        orderPaymentHandler.onChargeRefunded(paymentIntentId, amountRefunded);
    }

    private Optional<UUID> extractOrderId(PaymentIntent paymentIntent) {
        Map<String, String> metadata = paymentIntent.getMetadata();
        if (metadata == null || !StringUtils.hasText(metadata.get(METADATA_ORDER_ID))) {
            log.warn("Missing 'order_id' in PaymentIntent [id={}] metadata. Ignoring.", paymentIntent.getId());
            return Optional.empty();
        }
        try {
            return Optional.of(UUID.fromString(metadata.get(METADATA_ORDER_ID)));
        } catch (IllegalArgumentException ex) {
            log.warn("Invalid UUID format for 'order_id' in PaymentIntent [id={}]: {}",
                    paymentIntent.getId(), metadata.get(METADATA_ORDER_ID));
            return Optional.empty();
        }
    }
}
