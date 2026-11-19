package com.hogiabao7725.barofy.ai.controller;

import com.hogiabao7725.barofy.ai.dto.request.AiChatRequest;
import com.hogiabao7725.barofy.ai.dto.response.AiChatResponse;
import com.hogiabao7725.barofy.ai.service.AiChatService;
import com.hogiabao7725.barofy.dto.common.ApiResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/ai")
@RequiredArgsConstructor
public class AiChatController {

    private final AiChatService aiChatService;

    @PostMapping("/chat")
    public ApiResponse<AiChatResponse> chat(
            @Valid @RequestBody AiChatRequest request
    ) {
        AiChatResponse response = aiChatService.chat(request);
        return ApiResponse.success("Message processed successfully", response);
    }
}
