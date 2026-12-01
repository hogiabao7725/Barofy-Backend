package com.hogiabao7725.barofy.ai.service;

import com.hogiabao7725.barofy.ai.constant.RagPromptConstants;
import dev.langchain4j.service.MemoryId;
import dev.langchain4j.service.SystemMessage;
import dev.langchain4j.service.UserMessage;
import dev.langchain4j.service.spring.AiService;

@AiService
public interface RagAssistant {

    @SystemMessage(RagPromptConstants.SYSTEM_PROMPT)
    String chat(@MemoryId String sessionId, @UserMessage String userMessage);
}
