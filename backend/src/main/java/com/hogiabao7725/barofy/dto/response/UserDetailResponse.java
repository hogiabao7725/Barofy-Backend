package com.hogiabao7725.barofy.dto.response;

import com.hogiabao7725.barofy.enums.UserRole;

import java.time.Instant;

public record UserDetailResponse(
        String id,
        String clerkId,
        String email,
        String name,
        String imageUrl,
        UserRole role,
        Instant createdAt,
        Instant updatedAt
) {
}
