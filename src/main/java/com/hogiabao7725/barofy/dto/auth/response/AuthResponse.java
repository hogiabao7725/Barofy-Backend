package com.hogiabao7725.barofy.dto.auth.response;

import com.hogiabao7725.barofy.dto.user.response.UserSummaryResponse;

public record AuthResponse(
        TokenResponse token,
        UserSummaryResponse user
) {
}
