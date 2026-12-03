package com.hogiabao7725.barofy.exception;

import com.hogiabao7725.barofy.dto.common.ApiResponse;
import io.jsonwebtoken.ExpiredJwtException;
import io.jsonwebtoken.JwtException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.orm.ObjectOptimisticLockingFailureException;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.DisabledException;
import org.springframework.security.authentication.LockedException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.validation.BindException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.HandlerMethodValidationException;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.multipart.MaxUploadSizeExceededException;

import java.util.LinkedHashMap;
import java.util.Map;

@RestControllerAdvice
@Slf4j
public class GlobalExceptionHandler {

    // ============================
    // Custom Application Exception
    // ============================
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

    // ==================================
    // Data Validation Exception (@Valid & Binding)
    // ==================================
    @ExceptionHandler({MethodArgumentNotValidException.class, BindException.class})
    public ResponseEntity<ApiResponse<Map<String, String>>> handleValidation(BindException ex) {
        Map<String, String> errors = new LinkedHashMap<>();
        for (FieldError error : ex.getFieldErrors()) {
            String message = error.isBindingFailure()
                    ? "Invalid format"
                    : error.getDefaultMessage();
            errors.putIfAbsent(error.getField(), message != null ? message : "Invalid value");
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

    // ==================================
    // Multipart / Upload Limit Exception
    // ==================================
    @ExceptionHandler(MaxUploadSizeExceededException.class)
    public ResponseEntity<ApiResponse<Void>> handleMaxUploadSizeExceeded(MaxUploadSizeExceededException ex) {
        log.warn("Upload size exceeded limit: {}", ex.getMessage());
        return buildResponse(ErrorCode.FILE_MAX_SIZE_EXCEEDED);
    }

    // ==================================
    // Malformed JSON Payload Exception
    // ==================================
    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<ApiResponse<Void>> handleHttpMessageNotReadable(HttpMessageNotReadableException ex) {
        log.warn("Malformed JSON payload or invalid format: {}", ex.getMessage());
        return buildResponse(ErrorCode.INVALID_INPUT);
    }

    // ===========================================
    // Parameter & Query Binding Exceptions
    // ===========================================
    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ResponseEntity<ApiResponse<Map<String, String>>> handleMethodArgumentTypeMismatch(MethodArgumentTypeMismatchException ex) {
        log.warn("Method argument type mismatch: param={}, value={}, requiredType={}",
                ex.getName(), ex.getValue(), ex.getRequiredType() != null ? ex.getRequiredType().getSimpleName() : "unknown");
        ErrorCode errorCode = ErrorCode.INVALID_INPUT;
        return ResponseEntity
                .status(errorCode.getHttpStatus())
                .body(ApiResponse.error(
                        errorCode.name(),
                        errorCode.getDefaultMessage(),
                        Map.of(ex.getName(), "Invalid format")
                ));
    }

    @ExceptionHandler(MissingServletRequestParameterException.class)
    public ResponseEntity<ApiResponse<Void>> handleMissingServletRequestParameter(MissingServletRequestParameterException ex) {
        log.warn("Missing required request parameter: {}", ex.getParameterName());
        return buildResponse(ErrorCode.INVALID_INPUT);
    }

    @ExceptionHandler(HandlerMethodValidationException.class)
    public ResponseEntity<ApiResponse<Void>> handleHandlerMethodValidation(HandlerMethodValidationException ex) {
        log.warn("Handler method validation failed: {}", ex.getMessage());
        return buildResponse(ErrorCode.INVALID_INPUT);
    }

    // ==================================
    // Concurrency & Optimistic Locking
    // ==================================
    @ExceptionHandler(ObjectOptimisticLockingFailureException.class)
    public ResponseEntity<ApiResponse<Void>> handleOptimisticLockingFailure(ObjectOptimisticLockingFailureException ex) {
        log.warn("Optimistic locking conflict: {}", ex.getMessage());
        return buildResponse(ErrorCode.CONCURRENT_MODIFICATION);
    }

    // ==================================
    // Other (Spring security, JWT,...)
    // ==================================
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

    @ExceptionHandler(BadCredentialsException.class)
    public ResponseEntity<ApiResponse<Void>> handleBadCredentials(BadCredentialsException ex) {
        log.warn("Bad credentials: {}", ex.getMessage());
        return buildResponse(ErrorCode.AUTH_INVALID_CREDENTIALS);
    }

    @ExceptionHandler(DisabledException.class)
    public ResponseEntity<ApiResponse<Void>> handleDisabledAccount(DisabledException ex) {
        log.warn("Account disabled: {}", ex.getMessage());
        return buildResponse(ErrorCode.AUTH_USER_INACTIVE);
    }

    @ExceptionHandler(LockedException.class)
    public ResponseEntity<ApiResponse<Void>> handleLockedAccount(LockedException ex) {
        log.warn("Account locked: {}", ex.getMessage());
        return buildResponse(ErrorCode.AUTH_USER_BANNED);
    }

    // Jwt
    @ExceptionHandler(ExpiredJwtException.class)
    public ResponseEntity<ApiResponse<Void>> handleExpiredJwtException(ExpiredJwtException ex) {
        log.warn("JWT expired: {}", ex.getMessage());
        return buildResponse(ErrorCode.AUTH_ACCESS_TOKEN_EXPIRED);
    }

    @ExceptionHandler(JwtException.class)
    public ResponseEntity<ApiResponse<Void>> handleJwtException(JwtException ex) {
        log.warn("JWT invalid: {}", ex.getMessage());
        return buildResponse(ErrorCode.AUTH_ACCESS_TOKEN_INVALID);
    }

    // ==================================
    // Fallback Exception
    // ==================================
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
