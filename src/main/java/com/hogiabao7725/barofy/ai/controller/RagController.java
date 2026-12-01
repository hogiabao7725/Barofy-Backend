package com.hogiabao7725.barofy.ai.controller;

import com.hogiabao7725.barofy.ai.dto.response.RagChatResponse;
import com.hogiabao7725.barofy.ai.service.RagChatService;
import com.hogiabao7725.barofy.dto.common.ApiResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/ai/rag")
@RequiredArgsConstructor
public class RagController {

    private final RagChatService ragChatService;

    @PostMapping("/chat")
    public ApiResponse<RagChatResponse> chat(
            @RequestParam(defaultValue = "test-session") String sessionId,
            @RequestParam String message
    ) {
        RagChatResponse response = ragChatService.chat(sessionId, message);
        return ApiResponse.success("Message processed successfully", response);
    }
}
