package com.hogiabao7725.barofy.dto.order.response;

import com.hogiabao7725.barofy.enums.OrderStatus;

import java.util.List;
import java.util.UUID;

public record OrderDetailResponse(
        UUID id,
        String orderNumber,
        OrderStatus status,
        boolean hasReviewed,
        OrderShippingAddressResponse shippingAddress,
        List<OrderItemResponse> items,
        OrderPricingResponse pricing,
        OrderPaymentResponse payment,
        OrderTimelineResponse timeline
) {}
