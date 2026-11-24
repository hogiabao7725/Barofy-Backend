package com.hogiabao7725.barofy.ai.dto.request;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.util.List;

public record AiChatRequest(
        @NotBlank(message = "Message must not be blank")
        String message,

        List<@Valid ChatMessage> history
) {
    public AiChatRequest {
        history = history == null ? List.of() : history;
    }

    public record ChatMessage(
            @NotNull(message = "Role must not be null")
            Role role,

            @NotBlank(message = "Content must not be blank")
            String content
    ) {
        public enum Role {
            USER,
            ASSISTANT
        }
    }
}