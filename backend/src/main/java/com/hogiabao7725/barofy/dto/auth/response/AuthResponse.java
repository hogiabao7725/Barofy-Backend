package com.hogiabao7725.barofy.dto.auth.response;

import com.hogiabao7725.barofy.dto.user.response.UserSummaryResponse;

public record AuthResponse(
        String accessToken,
//        String refreshToken,
        UserSummaryResponse user
) {
}
