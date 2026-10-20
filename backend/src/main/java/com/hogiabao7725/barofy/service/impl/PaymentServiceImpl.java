package com.hogiabao7725.barofy.service.impl;

import com.hogiabao7725.barofy.config.properties.OrderExpirationProperties;
import com.hogiabao7725.barofy.dto.payment.response.PaymentIntentResponse;
import com.hogiabao7725.barofy.dto.payment.response.PaymentStatusResponse;
import com.hogiabao7725.barofy.entity.Order;
import com.hogiabao7725.barofy.enums.OrderStatus;
import com.hogiabao7725.barofy.enums.PaymentMethod;
import com.hogiabao7725.barofy.exception.AppException;
import com.hogiabao7725.barofy.exception.ErrorCode;
import com.hogiabao7725.barofy.service.OrderService;
import com.hogiabao7725.barofy.service.PaymentService;
import com.stripe.exception.StripeException;
import com.stripe.model.PaymentIntent;
import com.stripe.net.RequestOptions;
import com.stripe.param.PaymentIntentCreateParams;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.math.RoundingMode;
import java.time.Instant;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class PaymentServiceImpl implements PaymentService {

    public static final String METADATA_ORDER_ID = "order_id";
    public static final String METADATA_ORDER_NUMBER = "order_number";
    public static final String METADATA_USER_ID = "user_id";

    private static final String CURRENCY_VND = "vnd";
    private static final String STATUS_SUCCEEDED = "succeeded";
    private static final String STATUS_PROCESSING = "processing";

    private static final Set<String> REUSABLE_STATUSES = Set.of(
            "requires_payment_method",
            "requires_confirmation",
            "requires_action"
    );

    private final OrderService orderService;
    private final OrderExpirationProperties orderExpirationProperties;

    @Override
    public PaymentIntentResponse createPaymentIntent(UUID userId, UUID orderId) {
        Order order = getAndValidateOrder(userId, orderId);
        long amount = extractAmountInVnd(order);

        // 1. Reuse existing valid PaymentIntent if available
        Optional<PaymentIntent> existingIntent = tryReuseExistingIntent(order, amount);
        if (existingIntent.isPresent()) {
            return new PaymentIntentResponse(existingIntent.get().getClientSecret());
        }

        // 2. Otherwise create a new PaymentIntent with Idempotency Key
        PaymentIntent newIntent = createNewStripeIntent(order, userId, amount);

        // 3. Persist new PaymentIntent ID to the order
        order.setPaymentIntentId(newIntent.getId());
        orderService.save(order);

        log.info("Created Stripe PaymentIntent [id={}] for order [id={}, number={}]",
                newIntent.getId(), order.getId(), order.getOrderNumber());
        return new PaymentIntentResponse(newIntent.getClientSecret());
    }

    @Override
    @Transactional(readOnly = true)
    public PaymentStatusResponse getPaymentStatus(UUID userId, UUID orderId) {
        Order order = orderService.getEntityByIdAndUserId(orderId, userId);
        return new PaymentStatusResponse(
                order.getStatus(),
                order.getPaymentStatus(),
                order.isPaid()
        );
    }

    private Order getAndValidateOrder(UUID userId, UUID orderId) {
        Order order = orderService.getEntityByIdAndUserId(orderId, userId);

        if (order.getPaymentMethod() != PaymentMethod.STRIPE) {
            throw new AppException(ErrorCode.ORDER_PAYMENT_METHOD_INVALID);
        }
        if (order.isPaid()) {
            throw new AppException(ErrorCode.ORDER_ALREADY_PAID);
        }
        if (order.getStatus() == OrderStatus.CANCELLED) {
            throw new AppException(ErrorCode.ORDER_ALREADY_CANCELLED);
        }

        if (order.getCreatedAt() != null
                && Instant.now().isAfter(order.getCreatedAt().plus(orderExpirationProperties.ttl()))) {
            throw new AppException(ErrorCode.ORDER_PAYMENT_EXPIRED);
        }

        return order;
    }

    private long extractAmountInVnd(Order order) {
        return order.getTotalAmount()
                .setScale(0, RoundingMode.HALF_UP)
                .longValueExact();
    }

    private Optional<PaymentIntent> tryReuseExistingIntent(Order order, long expectedAmount) {
        String existingIntentId = order.getPaymentIntentId();
        if (!StringUtils.hasText(existingIntentId)) {
            return Optional.empty();
        }

        try {
            PaymentIntent intent = PaymentIntent.retrieve(existingIntentId);
            String status = intent.getStatus();

            // Guard against delayed webhooks if customer has already paid on Stripe
            if (STATUS_SUCCEEDED.equals(status)) {
                throw new AppException(ErrorCode.ORDER_ALREADY_PAID);
            }

            // Return active intent while processing at gateway
            if (STATUS_PROCESSING.equals(status)) {
                log.info("PaymentIntent [id={}] is processing for order [id={}]", intent.getId(), order.getId());
                return Optional.of(intent);
            }

            // Reuse pending intent if amount is unchanged
            if (REUSABLE_STATUSES.contains(status) && Objects.equals(intent.getAmount(), expectedAmount)) {
                log.info("Reusing active PaymentIntent [id={}, status={}] for order [id={}]",
                        intent.getId(), status, order.getId());
                return Optional.of(intent);
            }
        } catch (StripeException ex) {
            log.warn("Cannot retrieve PaymentIntent [id={}]: {}. Creating a new one.",
                    existingIntentId, ex.getMessage());
        }

        return Optional.empty();
    }

    private PaymentIntent createNewStripeIntent(Order order, UUID userId, long amount) {
        try {
            PaymentIntentCreateParams params = PaymentIntentCreateParams.builder()
                    .setAmount(amount)
                    .setCurrency(CURRENCY_VND)
                    .putMetadata(METADATA_ORDER_ID, order.getId().toString())
                    .putMetadata(METADATA_ORDER_NUMBER, order.getOrderNumber())
                    .putMetadata(METADATA_USER_ID, userId.toString())
                    .setAutomaticPaymentMethods(
                            PaymentIntentCreateParams.AutomaticPaymentMethods.builder()
                                    .setEnabled(true)
                                    .build()
                    )
                    .build();

            RequestOptions requestOptions = RequestOptions.builder()
                    .setIdempotencyKey(buildIdempotencyKey(order, amount))
                    .build();

            return PaymentIntent.create(params, requestOptions);
        } catch (StripeException ex) {
            log.error("Stripe error while creating PaymentIntent for order [id={}]: {}",
                    order.getId(), ex.getMessage(), ex);
            throw new AppException(ErrorCode.PAYMENT_INTENT_CREATION_FAILED);
        }
    }

    private String buildIdempotencyKey(Order order, long amount) {
        String previousPi = StringUtils.hasText(order.getPaymentIntentId())
                ? order.getPaymentIntentId()
                : "init";
        return String.format("pi_order_%s_amt_%d_prev_%s", order.getId(), amount, previousPi);
    }
}
