package com.hogiabao7725.barofy.dto.auth.request;

import com.hogiabao7725.barofy.util.StringNormalizer;
import jakarta.validation.constraints.NotBlank;

public record LoginRequest(
        @NotBlank(message = "Email cannot be blank")
        String email,

        @NotBlank(message = "Password cannot be blank")
        String password
) {
    public LoginRequest {
        email = email != null ? StringNormalizer.trimToNull(email).toLowerCase() : null;
    }
}
