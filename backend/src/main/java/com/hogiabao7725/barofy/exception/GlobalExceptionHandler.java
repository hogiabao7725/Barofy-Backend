package com.hogiabao7725.barofy.exception;

import com.hogiabao7725.barofy.dto.common.ApiResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.oauth2.core.OAuth2AuthenticationException;
import org.springframework.security.oauth2.jwt.JwtValidationException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.multipart.MaxUploadSizeExceededException;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestControllerAdvice
@Slf4j
public class GlobalExceptionHandler {

    // Custom Application Exception
    @ExceptionHandler(AppException.class)
    public ResponseEntity<ApiResponse<Void>> handleAppException(AppException ex) {
        ErrorCode errorCode = ex.getErrorCode();

        if (errorCode.getHttpStatus().is5xxServerError() || ex.getCause() != null) {
            log.error("Application technical error: [code={}, message={}]", errorCode.name(), ex.getMessage(), ex);
        } else {
            log.warn("Business validation error: [code={}, message={}]", errorCode.name(), ex.getMessage());
        }

        return ResponseEntity
                .status(errorCode.getHttpStatus())
                .body(ApiResponse.error(errorCode.name(), ex.getMessage()));
    }

    // Data Validation Exception (@Valid)
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ApiResponse<Map<String, String>>> handleValidation(MethodArgumentNotValidException ex) {
        Map<String, String> errors = new HashMap<>();
        for (FieldError error : ex.getFieldErrors()) {
            String message = error.getDefaultMessage() != null ? error.getDefaultMessage() : "Invalid value";
            errors.putIfAbsent(error.getField(), message);
        }

        ErrorCode errorCode = ErrorCode.INVALID_INPUT;
        log.warn("Validation error: {}", errors);

        return ResponseEntity
                .status(errorCode.getHttpStatus())
                .body(ApiResponse.error(
                        errorCode.name(),
                        errorCode.getDefaultMessage(),
                        errors
                ));
    }

    // Multipart / Upload Limit Exception
    @ExceptionHandler(MaxUploadSizeExceededException.class)
    public ResponseEntity<ApiResponse<Void>> handleMaxUploadSizeExceeded(MaxUploadSizeExceededException ex) {
        log.warn("Upload size exceeded limit: {}", ex.getMessage());
        return buildResponse(ErrorCode.FILE_MAX_SIZE_EXCEEDED);
    }

    // Other (Spring security, oauth2,...)
    @ExceptionHandler(AccessDeniedException.class)
    public ResponseEntity<ApiResponse<Void>> handleAccessDenied(AccessDeniedException ex) {
        log.warn("Access denied: {}", ex.getMessage());
        return buildResponse(ErrorCode.AUTH_FORBIDDEN);
    }

    @ExceptionHandler(AuthenticationException.class)
    public ResponseEntity<ApiResponse<Void>> handleAuthenticationException(AuthenticationException ex) {
        log.warn("Authentication failed: {}", ex.getMessage());
        return buildResponse(ErrorCode.AUTH_UNAUTHORIZED);
    }

    @ExceptionHandler(OAuth2AuthenticationException.class)
    public ResponseEntity<ApiResponse<Void>> handleOAuth2Authentication(OAuth2AuthenticationException ex) {
        log.warn("OAuth2 authentication error: {}", ex.getMessage());
        if (ex.getCause() instanceof JwtValidationException
                || (ex.getMessage() != null && ex.getMessage().toLowerCase().contains("expired"))) {
            return buildResponse(ErrorCode.AUTH_ACCESS_TOKEN_EXPIRED);
        }
        return buildResponse(ErrorCode.AUTH_ACCESS_TOKEN_INVALID);
    }

    // Fallback Exception
    @ExceptionHandler(Exception.class)
    public ResponseEntity<ApiResponse<Void>> handleAll(Exception ex) {
        log.error("Unhandled internal server error: ", ex);
        return buildResponse(ErrorCode.INTERNAL_SERVER_ERROR);
    }

    // Helper methods
    private ResponseEntity<ApiResponse<Void>> buildResponse(ErrorCode errorCode) {
        return ResponseEntity
                .status(errorCode.getHttpStatus())
                .body(ApiResponse.error(errorCode.name(), errorCode.getDefaultMessage()));
    }
}
