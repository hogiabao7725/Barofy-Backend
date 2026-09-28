package com.hogiabao7725.barofy.security.config;

import lombok.experimental.UtilityClass;

@UtilityClass
public class SecurityEndpoints {

    public static final String[] PUBLIC_URLS = {
            // Webhooks (Clerk, Stripe)
            "/webhooks/**",
            "/payment/webhook",

            // Swagger / OpenAPI
            "/swagger-ui/**",
            "/swagger-ui.html",
            "/v3/api-docs/**",

            // Health check & Error dispatching
            "/health",
            "/error"
    };

    public static final String[] PUBLIC_GET_URLS = {
            "/products",
            "/products/**"
    };

    public static final String[] ADMIN_URLS = {
            "/admin/**"
    };
}