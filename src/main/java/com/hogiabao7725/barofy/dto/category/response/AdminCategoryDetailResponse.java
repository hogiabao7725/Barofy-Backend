package com.hogiabao7725.barofy.dto.category.response;

import java.time.Instant;
import java.util.UUID;

public record AdminCategoryDetailResponse(
        UUID id,
        String name,
        String imageUrl,
        String description,
        boolean isActive,
        Instant createdAt,
        Instant updatedAt
) {
}
