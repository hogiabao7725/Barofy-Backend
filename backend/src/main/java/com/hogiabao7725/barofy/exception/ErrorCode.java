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
    AUTH_FORBIDDEN("Access denied", HttpStatus.FORBIDDEN),

    // === Clerk Webhook ===
    WEBHOOK_CLERK_INVALID_SIGNATURE("Invalid Clerk webhook signature", HttpStatus.UNAUTHORIZED),
    WEBHOOK_CLERK_INVALID_PAYLOAD("Invalid Clerk webhook payload format", HttpStatus.BAD_REQUEST),

    // === User ===
    USER_NOT_FOUND("User not found", HttpStatus.NOT_FOUND),

    // === File Storage ===
    FILE_EMPTY("Uploaded file must not be empty", HttpStatus.BAD_REQUEST),
    FILE_INVALID_PATH("Invalid file path", HttpStatus.BAD_REQUEST),
    FILE_UPLOAD_FAILED("Failed to upload file", HttpStatus.INTERNAL_SERVER_ERROR),
    FILE_DELETE_FAILED("Failed to delete file", HttpStatus.INTERNAL_SERVER_ERROR);

    private final String defaultMessage;
    private final HttpStatus httpStatus;

    ErrorCode(String defaultMessage, HttpStatus httpStatus) {
        this.defaultMessage = defaultMessage;
        this.httpStatus = httpStatus;
    }
}
