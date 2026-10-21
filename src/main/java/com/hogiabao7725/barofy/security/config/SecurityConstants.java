package com.hogiabao7725.barofy.security.config;

import lombok.experimental.UtilityClass;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;

import java.util.List;

@UtilityClass
public class SecurityConstants {

    public static final List<String> CORS_ALLOWED_METHODS = List.of(
            HttpMethod.GET.name(),
            HttpMethod.POST.name(),
            HttpMethod.PUT.name(),
            HttpMethod.PATCH.name(),
            HttpMethod.DELETE.name(),
            HttpMethod.OPTIONS.name()
    );

    public static final List<String> CORS_ALLOWED_HEADERS = List.of(
            HttpHeaders.AUTHORIZATION,
            HttpHeaders.CONTENT_TYPE,
            HttpHeaders.ACCEPT,
            "X-Requested-With",
            "X-Correlation-Id"
    );

    public static final List<String> CORS_EXPOSED_HEADERS = List.of(
            HttpHeaders.AUTHORIZATION,
            "X-Correlation-Id"
    );

    public static final long CORS_MAX_AGE_SECS = 3600L;
}