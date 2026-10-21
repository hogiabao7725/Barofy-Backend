package com.hogiabao7725.barofy.dto.auth.response;

import com.hogiabao7725.barofy.enums.UserRole;
import com.hogiabao7725.barofy.enums.UserStatus;

import java.util.UUID;

public record RegisterResponse(
        UUID id,
        String email,
        String name,
        String imageUrl,
        UserRole role,
        UserStatus status
) {
}
