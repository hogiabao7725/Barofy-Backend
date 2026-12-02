package com.hogiabao7725.barofy.security.config;

import lombok.experimental.UtilityClass;

@UtilityClass
public class SecurityEndpoints {

    public static final String[] JWT_EXCLUDED_URLS = {
            "/auth/**",
            "/webhooks/**"
    };

    public static final String[] PUBLIC_URLS = {
            // Webhooks
            "/webhooks/**",
            "/payment/webhook",

            // Security
            "/auth/**",

            // Swagger / OpenAPI
            "/swagger-ui/**",
            "/swagger-ui.html",
            "/v3/api-docs/**",

            // AI RAG Chat
            "/ai/rag/chat",

            // Health check & Error dispatching
            "/health",
            "/error"
    };

    public static final String[] PUBLIC_GET_URLS = {
            "/products",
            "/products/**",
            "/categories",
            "/categories/**",
            "/reviews/products/**",
            "/configs/**"
    };

    public static final String[] ADMIN_URLS = {
            "/admin/**"
    };
}