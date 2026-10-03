package com.hogiabao7725.barofy.dto.user.response;

import com.hogiabao7725.barofy.enums.UserRole;

import java.util.UUID;

public record UserSummaryResponse(
        UUID id,
        String email,
        String name,
        String imageUrl,
        UserRole role
) {
}
