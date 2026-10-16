package com.hogiabao7725.barofy.config.properties;

import jakarta.validation.constraints.NotBlank;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

@ConfigurationProperties(prefix = "app.stripe")
@Validated
public record StripeProperties(
        @NotBlank(message = "Stripe secret key must not be blank")
        String secretKey,

        @NotBlank(message = "Stripe publishable key must not be blank")
        String publishableKey,

        @NotBlank(message = "Stripe webhook secret must not be blank")
        String webhookSecret,

        @NotBlank(message = "Stripe currency must not be blank")
        String currency
) {
}
