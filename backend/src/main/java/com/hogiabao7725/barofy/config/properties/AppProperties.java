package com.hogiabao7725.barofy.config.properties;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

import java.util.List;

@ConfigurationProperties(prefix = "app")
@Validated
public record AppProperties(
        @Valid
        @NotNull(message = "Admin config must not be null")
        Admin admin,

        @Valid
        @NotNull(message = "Clerk config must not be null")
        Clerk clerk,

        @Valid
        @NotNull(message = "Cors config must not be null")
        Cors cors
) {
    public record Admin(
            @NotBlank(message = "Admin email must not be blank")
            @Email(message = "Admin email must be valid")
            String email
    ) {}

    public record Clerk(
            @NotBlank(message = "Clerk webhook secret must not be blank")
            String webhookSecret
    ) {}

    public record Cors(
            @NotEmpty(message = "Allowed origins must not be empty")
            List<String> allowedOrigins
    ) {}
}
