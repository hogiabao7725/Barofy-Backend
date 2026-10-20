package com.hogiabao7725.barofy.service;

public interface StripeWebhookService {

    void handleWebhook(String payload, String sigHeader);
}
