package com.hogiabao7725.barofy.dto.review.response;

import java.time.Instant;
import java.util.UUID;

public record ReviewResponse(
        UUID id,
        UUID orderId,
        ReviewProductResponse product,
        Integer rating,
        String comment,
        Instant createdAt,
        Instant updatedAt
) {}
