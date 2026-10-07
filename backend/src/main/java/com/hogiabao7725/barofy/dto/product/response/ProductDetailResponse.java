package com.hogiabao7725.barofy.dto.product.response;

import com.hogiabao7725.barofy.dto.category.response.CategoryBriefResponse;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

public record ProductDetailResponse(
        UUID id,
        String name,
        String description,
        CategoryBriefResponse category,
        BigDecimal price,
        Integer stock,
        List<String> imageUrls,
        BigDecimal averageRating,
        Integer totalReviews
) {}
