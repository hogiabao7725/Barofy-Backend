package com.hogiabao7725.barofy.config.properties;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

import java.time.Duration;

@ConfigurationProperties(prefix = "app.refresh-token")
@Validated
public record RefreshTokenProperties(
        @NotNull(message = "Refresh token expiration must not be null")
        Duration expiration,

        @NotBlank(message = "Refresh token prefix must not be blank")
        String prefix
) {
}