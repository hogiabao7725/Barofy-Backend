package com.hogiabao7725.barofy.service.impl;

import com.hogiabao7725.barofy.config.properties.StripeProperties;
import com.hogiabao7725.barofy.exception.AppException;
import com.hogiabao7725.barofy.exception.ErrorCode;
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

@Service
@RequiredArgsConstructor
@Slf4j
public class StripeWebhookServiceImpl implements StripeWebhookService {

    private final StripeProperties stripeProperties;

    private static final String EVENT_PAYMENT_SUCCEEDED = "payment_intent.succeeded";
    private static final String EVENT_PAYMENT_FAILED = "payment_intent.payment_failed";
    private static final String EVENT_PAYMENT_CANCELED = "payment_intent.canceled";
    private static final String EVENT_CHARGE_REFUNDED = "charge.refunded";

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
        String orderId = extractOrderId(paymentIntent.getMetadata());
        log.info("Payment Succeeded -> [PaymentIntentId: {}, OrderId: {}, Amount: {} {}]",
                paymentIntent.getId(), orderId, paymentIntent.getAmount(), paymentIntent.getCurrency());

        // TODO: Implement Business Logic (Idempotency check, update Order -> CONFIRMED, Payment -> PAID)
    }

    private void handlePaymentFailure(PaymentIntent paymentIntent) {
        String orderId = extractOrderId(paymentIntent.getMetadata());
        String failureReason = Optional.ofNullable(paymentIntent.getLastPaymentError())
                .map(StripeError::getMessage)
                .orElse("Unknown reason");

        log.warn("Payment Failed -> [PaymentIntentId: {}, OrderId: {}, Reason: {}]",
                paymentIntent.getId(), orderId, failureReason);

        // TODO: Implement Business Logic (Update Order -> CANCELLED, Payment -> FAILED, restore inventory)
    }

    private void handlePaymentCancellation(PaymentIntent paymentIntent) {
        String orderId = extractOrderId(paymentIntent.getMetadata());
        log.info("Payment Canceled -> [PaymentIntentId: {}, OrderId: {}, Reason: {}]",
                paymentIntent.getId(), orderId, paymentIntent.getCancellationReason());

        // TODO: Implement Business Logic (Update Order -> CANCELLED, Payment -> CANCELLED, restore inventory)
    }

    private void handleChargeRefund(Charge charge) {
        String paymentIntentId = charge.getPaymentIntent();
        log.info("Charge Refunded -> [ChargeId: {}, PaymentIntentId: {}, AmountRefunded: {}]",
                charge.getId(), paymentIntentId, charge.getAmountRefunded());

        // TODO: Implement Business Logic (Find order by paymentIntentId, update Payment -> REFUNDED)
    }

    private String extractOrderId(Map<String, String> metadata) {
        if (metadata == null || !metadata.containsKey("order_id")) {
            log.warn("Data Integrity Warning: PaymentIntent metadata is missing 'order_id'");
            return "UNKNOWN";
        }
        return metadata.get("order_id");
    }
}
