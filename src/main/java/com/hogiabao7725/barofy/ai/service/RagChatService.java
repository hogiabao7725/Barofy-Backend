package com.hogiabao7725.barofy.ai.service;

import com.hogiabao7725.barofy.ai.dto.response.RagChatResponse;

import java.util.UUID;

public interface RagChatService {

    RagChatResponse chat(String sessionId, UUID currentUserId, String userMessage);
}
