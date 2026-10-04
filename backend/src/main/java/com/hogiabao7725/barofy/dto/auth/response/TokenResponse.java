package com.hogiabao7725.barofy.dto.auth.response;

public record TokenResponse(
        String accessToken,
        String refreshToken
) {
}
