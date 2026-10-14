package com.hogiabao7725.barofy.dto.order.response;

import com.hogiabao7725.barofy.enums.PaymentMethod;
import com.hogiabao7725.barofy.enums.PaymentStatus;

public record OrderPaymentResponse(
        PaymentMethod method,
        PaymentStatus status
) {}
