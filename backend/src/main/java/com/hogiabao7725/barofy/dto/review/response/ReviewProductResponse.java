package com.hogiabao7725.barofy.dto.review.response;

import java.util.UUID;

public record ReviewProductResponse(
        UUID id,
        String name,
        String imageUrl
) {}
