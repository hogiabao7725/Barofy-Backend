package com.hogiabao7725.barofy.security.jwt;

import java.util.UUID;

public record TokenClaims(
        UUID userId,
        String email,
        String role
) {}
