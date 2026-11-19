package com.hogiabao7725.barofy.ai.dto.response;

import lombok.Builder;

import java.math.BigDecimal;
import java.util.UUID;

@Builder
public record AiProductCardResponse(
        UUID id,
        String name,
        BigDecimal price,
        Integer stock,
        Status status,
        String imageUrl,
        BigDecimal rating,
        Integer reviewsCount,
        String categoryName
) {
    public enum Status {
        IN_STOCK,
        OUT_OF_STOCK,
        DISCONTINUED
    }
}