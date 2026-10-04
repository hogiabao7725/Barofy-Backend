package com.hogiabao7725.barofy.dto.auth.request;

import com.hogiabao7725.barofy.util.StringNormalizer;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Builder;

@Builder
public record RegisterRequest(
        @NotBlank(message = "Email cannot be blank")
        @Email(message = "Invalid email format")
        String email,

        @NotBlank(message = "Password cannot be blank")
        @Size(min = 6, message = "Password must be at least 6 characters")
        String password,

        @NotBlank(message = "Name cannot be blank")
        String name
) {
    public RegisterRequest {
        email = email != null ? StringNormalizer.trimToNull(email).toLowerCase() : null;
        name = StringNormalizer.trimToNull(name);
    }
}
