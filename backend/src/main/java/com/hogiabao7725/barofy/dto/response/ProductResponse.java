package com.hogiabao7725.barofy.dto.response;

import lombok.Builder;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

@Builder
public record ProductResponse(
        String id,
        String name,
        String description,
        BigDecimal price,
        Integer stock,
        String category,
        List<String> images,
        BigDecimal averageRating,
        Integer totalReviews,
        Instant createdAt,
        Instant updatedAt
) {
}
