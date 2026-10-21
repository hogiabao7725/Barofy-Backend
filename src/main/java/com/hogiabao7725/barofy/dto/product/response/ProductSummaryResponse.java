package com.hogiabao7725.barofy.dto.product.response;


import java.math.BigDecimal;
import java.util.UUID;

public record ProductSummaryResponse(
        UUID id,
        String name,
        ProductCategoryResponse category,
        BigDecimal price,
        Integer stock,
        String imageUrl,
        BigDecimal averageRating,
        Integer totalReviews
) {}
