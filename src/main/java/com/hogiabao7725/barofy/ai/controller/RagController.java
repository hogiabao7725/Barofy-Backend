package com.hogiabao7725.barofy.ai.controller;

import com.hogiabao7725.barofy.ai.service.RagAssistant;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/ai/rag")
@RequiredArgsConstructor
public class RagController {

    private final RagAssistant ragAssistant;

    @PostMapping("/chat")
    public ResponseEntity<String> chat(
            @RequestParam(defaultValue = "test-session") String sessionId,
            @RequestParam String message
    ) {
        return ResponseEntity.ok(ragAssistant.chat(sessionId, message));
    }
}
