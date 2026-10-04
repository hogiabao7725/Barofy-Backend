package com.hogiabao7725.barofy.security.jwt;

import java.util.UUID;

public record UserPrincipal(
        UUID id,
        String email
) {}
