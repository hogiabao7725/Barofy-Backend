package com.hogiabao7725.barofy.ai.dto.response;

import com.hogiabao7725.barofy.entity.Order;
import com.hogiabao7725.barofy.enums.OrderStatus;
import com.hogiabao7725.barofy.enums.PaymentStatus;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

public record RagOrderCardResponse(
        UUID id,
        String orderNumber,
        OrderStatus status,
        PaymentStatus paymentStatus,
        BigDecimal totalAmount,
        Integer totalItems,
        String firstItemName,
        String firstItemImage,
        Instant createdAt
) {
    public static RagOrderCardResponse from(Order order, String firstItemImageUrl) {
        return new RagOrderCardResponse(
                order.getId(),
                order.getOrderNumber(),
                order.getStatus(),
                order.getPaymentStatus(),
                order.getTotalAmount(),
                order.getTotalItems(),
                order.getFirstItemName(),
                firstItemImageUrl,
                order.getCreatedAt()
        );
    }
}