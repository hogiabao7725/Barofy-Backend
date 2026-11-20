package com.hogiabao7725.barofy.ai.dto.model;

import java.util.List;

public record AiRagInternalResult(
        String reply,
        List<String> recommendedProductIds
) {
    public AiRagInternalResult {
        reply = reply == null ? "" : reply;
        recommendedProductIds = recommendedProductIds == null
                ? List.of()
                : List.copyOf(recommendedProductIds);
    }
}