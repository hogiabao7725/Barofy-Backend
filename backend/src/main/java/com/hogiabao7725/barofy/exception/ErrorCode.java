package com.hogiabao7725.barofy.exception;

import lombok.Getter;
import org.springframework.http.HttpStatus;

@Getter
public enum ErrorCode {
    // === System ===
    INTERNAL_SERVER_ERROR("Internal server error", HttpStatus.INTERNAL_SERVER_ERROR),

    // === Authentication ===
    AUTH_ACCESS_TOKEN_EXPIRED("Access token expired", HttpStatus.UNAUTHORIZED),
    AUTH_ACCESS_TOKEN_INVALID("Invalid access token", HttpStatus.UNAUTHORIZED),
    AUTH_UNAUTHORIZED("Authentication required", HttpStatus.UNAUTHORIZED),
    AUTH_FORBIDDEN("Access denied", HttpStatus.FORBIDDEN);

    private final String defaultMessage;
    private final HttpStatus httpStatus;

    ErrorCode(String defaultMessage, HttpStatus httpStatus) {
        this.defaultMessage = defaultMessage;
        this.httpStatus = httpStatus;
    }
}
