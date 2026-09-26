package com.hogiabao7725.barofy.controller;

import com.hogiabao7725.barofy.dto.common.ApiResponse;
import com.hogiabao7725.barofy.service.ClerkWebHookService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/webhooks")
@RequiredArgsConstructor
public class WebhookController {

    private final ClerkWebHookService clerkWebHookService;

    @PostMapping("/clerk")
    public ApiResponse<Void> handleClerkWebhook(
            @RequestBody String payload,
            @RequestHeader(ClerkWebHookService.SVIX_ID_HEADER) String svixId,
            @RequestHeader(ClerkWebHookService.SVIX_TIMESTAMP_HEADER) String svixTimestamp,
            @RequestHeader(ClerkWebHookService.SVIX_SIGNATURE_HEADER) String svixSignature
    ) {
        clerkWebHookService.handleClerkWebhook(payload, svixId, svixTimestamp, svixSignature);
        return ApiResponse.success("Webhook processed successfully");
    }
}
