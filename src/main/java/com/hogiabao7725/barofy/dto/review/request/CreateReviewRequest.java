package com.hogiabao7725.barofy.dto.review.request;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.util.UUID;

public record CreateReviewRequest(
        @NotNull(message = "Order ID must not be null")
        UUID orderId,

        @NotNull(message = "Product ID must not be null")
        UUID productId,

        @NotNull(message = "Rating must not be null")
        @Min(value = 1, message = "Rating must be at least 1 star")
        @Max(value = 5, message = "Rating cannot exceed 5 stars")
        Integer rating,

        @Size(max = 500, message = "Comment must not exceed 500 characters")
        String comment
) {}
