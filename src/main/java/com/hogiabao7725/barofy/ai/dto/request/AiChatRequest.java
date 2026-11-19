package com.hogiabao7725.barofy.ai.dto.request;

import jakarta.validation.constraints.NotBlank;
import java.util.List;

public record AiChatRequest(
        @NotBlank(message = "Message must not be blank")
        String message,

        List<ChatMessage> history
) {
    public AiChatRequest {
        history = history == null ? List.of() : history;
    }

    public record ChatMessage(
            String role,
            String content
    ) {}
}
