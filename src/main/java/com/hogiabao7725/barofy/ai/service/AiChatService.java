package com.hogiabao7725.barofy.ai.service;

import com.hogiabao7725.barofy.ai.dto.request.AiChatRequest;
import com.hogiabao7725.barofy.ai.dto.response.AiChatResponse;

public interface AiChatService {

    AiChatResponse chat(AiChatRequest request);
}
