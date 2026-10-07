package com.hogiabao7725.barofy.dto.product.response;

import com.hogiabao7725.barofy.dto.category.response.CategoryBriefResponse;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

public record AdminProductSummaryResponse(
        UUID id,
        String name,
        CategoryBriefResponse category,
        BigDecimal price,
        Integer stock,
        String imageUrl,
        boolean isActive,
        BigDecimal averageRating,
        Integer totalReviews,
        Instant createdAt,
        Instant updatedAt
) {}
