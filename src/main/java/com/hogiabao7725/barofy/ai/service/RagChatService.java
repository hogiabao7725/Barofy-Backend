package com.hogiabao7725.barofy.ai.service;

import com.hogiabao7725.barofy.ai.dto.response.RagChatResponse;

public interface RagChatService {

    RagChatResponse chat(String sessionId, String message);
}
