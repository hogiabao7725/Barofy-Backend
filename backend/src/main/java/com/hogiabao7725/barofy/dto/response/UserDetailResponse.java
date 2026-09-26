package com.hogiabao7725.barofy.dto.response;

import java.time.Instant;

public record UserDetailResponse(
        String id,
        String clerkId,
        String email,
        String name,
        String imageUrl,
        Instant createdAt,
        Instant updatedAt
) {
}
