package com.hogiabao7725.barofy.ai.dto.response;

import com.hogiabao7725.barofy.ai.enums.ProductStockStatus;
import com.hogiabao7725.barofy.entity.Product;
import lombok.Builder;

import java.math.BigDecimal;
import java.util.UUID;

@Builder
public record RagProductCardResponse(
        UUID id,
        String name,
        BigDecimal price,
        Integer stock,
        ProductStockStatus status,
        String imageUrl,
        BigDecimal rating,
        Integer reviewsCount,
        String categoryName
) {
    public static RagProductCardResponse from(Product product, String imageUrl) {
        return RagProductCardResponse.builder()
                .id(product.getId())
                .name(product.getName())
                .price(product.getPrice())
                .stock(product.getStock())
                .status(ProductStockStatus.from(product))
                .imageUrl(imageUrl)
                .rating(product.getAverageRating())
                .reviewsCount(product.getTotalReviews())
                .categoryName(product.getCategory() != null ? product.getCategory().getName() : null)
                .build();
    }
}