package com.hogiabao7725.barofy.ai.dto.response;

import java.util.List;

public record AiChatResponse(
        String reply,
        List<AiProductCardResponse> suggestedProducts
) {
    public AiChatResponse {
        reply = reply == null ? "" :  reply;
        suggestedProducts = suggestedProducts == null ? List.of() : suggestedProducts;
    }
}
