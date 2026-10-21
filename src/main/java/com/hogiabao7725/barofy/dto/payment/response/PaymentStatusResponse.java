package com.hogiabao7725.barofy.dto.payment.response;

import com.hogiabao7725.barofy.enums.OrderStatus;
import com.hogiabao7725.barofy.enums.PaymentStatus;

public record PaymentStatusResponse(
        OrderStatus status,
        PaymentStatus paymentStatus,
        boolean isPaid
) {
}
