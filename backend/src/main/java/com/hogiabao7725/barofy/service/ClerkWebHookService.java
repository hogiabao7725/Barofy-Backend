package com.hogiabao7725.barofy.service;

import java.util.Map;

public interface ClerkWebHookService {

    String SVIX_ID_HEADER = "svix-id";
    String SVIX_TIMESTAMP_HEADER = "svix-timestamp";
    String SVIX_SIGNATURE_HEADER = "svix-signature";

    void handleClerkWebhook(String payload, String svixId, String svixTimestamp, String svixSignature);
}
