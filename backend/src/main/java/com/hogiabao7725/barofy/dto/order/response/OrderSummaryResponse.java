package com.hogiabao7725.barofy.dto.order.response;

import com.hogiabao7725.barofy.enums.OrderStatus;

import java.time.Instant;
import java.util.UUID;

public record OrderSummaryResponse(
        UUID id,
        String orderNumber,
        OrderStatus status,
        boolean hasReviewed,
        OrderItemPreviewResponse itemPreview,
        OrderPricingResponse pricing,
        OrderPaymentResponse payment,
        Instant createdAt,
        Instant updatedAt
) {}
