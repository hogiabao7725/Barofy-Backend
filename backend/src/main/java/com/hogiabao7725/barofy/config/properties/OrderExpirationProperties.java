package com.hogiabao7725.barofy.config.properties;

import jakarta.validation.constraints.NotNull;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

import java.time.Duration;

@ConfigurationProperties(prefix = "app.order.expiration")
@Validated
public record OrderExpirationProperties(
        @NotNull(message = "Order expiration TTL must not be null")
        Duration ttl,

        @NotNull(message = "Scheduler fixed delay must not be null")
        Long fixedDelayMs
) {
}
