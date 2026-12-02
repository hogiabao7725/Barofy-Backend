package com.hogiabao7725.barofy.ai.controller;

import com.hogiabao7725.barofy.ai.dto.response.RagChatResponse;
import com.hogiabao7725.barofy.ai.service.RagChatService;
import com.hogiabao7725.barofy.dto.common.ApiResponse;
import com.hogiabao7725.barofy.security.jwt.UserPrincipal;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

@RestController
@RequestMapping("/ai/rag")
@RequiredArgsConstructor
public class RagController {

    private final RagChatService ragChatService;

    @PostMapping("/chat")
    public ApiResponse<RagChatResponse> chat(
            @AuthenticationPrincipal UserPrincipal principal,
            @RequestParam(defaultValue = "test-session") String sessionId,
            @RequestParam String message
    ) {
        UUID currentUserId = principal != null ? principal.id() : null;
        RagChatResponse response = ragChatService.chat(sessionId, currentUserId, message);
        return ApiResponse.success("Message processed successfully", response);
    }
}
