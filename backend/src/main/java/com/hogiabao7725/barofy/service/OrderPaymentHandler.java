package com.hogiabao7725.barofy.service;

import java.util.UUID;

public interface OrderPaymentHandler {

    void onPaymentSuccess(UUID orderId);

    void onPaymentFailure(UUID orderId, String failureReason);

    void onPaymentCancelled(UUID orderId, String reason);

    void onChargeRefunded(String paymentIntentId, long amountRefunded);
}