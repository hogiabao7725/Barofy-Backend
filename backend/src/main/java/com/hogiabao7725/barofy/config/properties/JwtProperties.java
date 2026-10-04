package com.hogiabao7725.barofy.config.properties;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

import java.time.Duration;

@ConfigurationProperties(prefix = "app.jwt")
@Validated
public record JwtProperties(
        @NotBlank(message = "JWT secret must not be blank")
        String secret,

        @NotNull(message = "JWT access token expiration must not be null")
        Duration accessExpiration,

        @NotBlank(message = "JWT blacklist prefix must not be blank")
        String accessBlacklistPrefix
) {
}