package com.hogiabao7725.barofy.service;

import com.hogiabao7725.barofy.dto.payment.response.PaymentIntentResponse;

import java.util.UUID;

public interface PaymentService {

    PaymentIntentResponse createPaymentIntent(UUID userId, UUID orderId);
}
