package com.hogiabao7725.barofy.dto.review.response;

import java.time.Instant;
import java.util.UUID;

public record ReviewItemResponse(
        UUID id,
        ReviewerResponse reviewer,
        Integer rating,
        String comment,
        Instant createdAt
) {}
