package com.hogiabao7725.barofy.dto.product.response;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

public record AdminProductDetailResponse(
        UUID id,
        String name,
        String description,
        ProductCategoryResponse category,
        BigDecimal price,
        Integer stock,
        List<ProductImageResponse> images,
        boolean isActive,
        BigDecimal averageRating,
        Integer totalReviews,
        Instant createdAt,
        Instant updatedAt
) {}
