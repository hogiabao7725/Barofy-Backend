package com.hogiabao7725.barofy.service;

import com.hogiabao7725.barofy.dto.payment.response.PaymentIntentResponse;
import com.hogiabao7725.barofy.dto.payment.response.PaymentStatusResponse;

import java.util.UUID;

public interface PaymentService {

    PaymentIntentResponse createPaymentIntent(UUID userId, UUID orderId);

    PaymentStatusResponse getPaymentStatus(UUID userId, UUID orderId);
}
