package com.hogiabao7725.barofy.ai.dto.response;

import java.util.List;

public record RagChatResponse(
        String reply,
        List<RagProductCardResponse> suggestedProducts,
        List<RagOrderCardResponse> suggestedOrders
) {
}
