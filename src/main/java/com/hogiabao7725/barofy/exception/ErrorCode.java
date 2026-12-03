package com.hogiabao7725.barofy.exception;

import lombok.Getter;
import org.springframework.http.HttpStatus;

@Getter
public enum ErrorCode {
    // === System ===
    INTERNAL_SERVER_ERROR("Internal server error", HttpStatus.INTERNAL_SERVER_ERROR),
    INVALID_INPUT("Invalid input", HttpStatus.BAD_REQUEST),
    CONCURRENT_MODIFICATION("Optimistic lock conflict: the resource was modified by another transaction", HttpStatus.CONFLICT),

    // === Authentication ===
    AUTH_EMAIL_ALREADY_EXISTS("Email is already registered", HttpStatus.CONFLICT),
    AUTH_ACCESS_TOKEN_EXPIRED("Access token expired", HttpStatus.UNAUTHORIZED),
    AUTH_ACCESS_TOKEN_INVALID("Invalid access token", HttpStatus.UNAUTHORIZED),
    AUTH_REFRESH_TOKEN_INVALID("Refresh token is invalid or expired", HttpStatus.UNAUTHORIZED),
    AUTH_UNAUTHORIZED("Authentication required", HttpStatus.UNAUTHORIZED),
    AUTH_INVALID_CREDENTIALS("Invalid email or password", HttpStatus.UNAUTHORIZED),
    AUTH_FORBIDDEN("Access denied", HttpStatus.FORBIDDEN),
    AUTH_USER_INACTIVE("User is inactive", HttpStatus.FORBIDDEN),
    AUTH_USER_BANNED("User is banned", HttpStatus.FORBIDDEN),

    // === User ===
    USER_NOT_FOUND("User not found", HttpStatus.NOT_FOUND),

    // === File Storage ===
    FILE_EMPTY("Uploaded file must not be empty", HttpStatus.BAD_REQUEST),
    FILE_INVALID_PATH("Invalid file path", HttpStatus.BAD_REQUEST),
    FILE_INVALID_TYPE("Invalid file type", HttpStatus.BAD_REQUEST),
    FILE_MAX_SIZE_EXCEEDED("File size limit exceeded", HttpStatus.BAD_REQUEST),
    FILE_UPLOAD_FAILED("Failed to upload file", HttpStatus.INTERNAL_SERVER_ERROR),
    FILE_DELETE_FAILED("Failed to delete file", HttpStatus.INTERNAL_SERVER_ERROR),

    // === Product ===
    PRODUCT_NOT_FOUND("Product not found", HttpStatus.NOT_FOUND),

    // === Category ===
    CATEGORY_NOT_FOUND("Category not found", HttpStatus.NOT_FOUND),
    CATEGORY_NAME_ALREADY_EXISTS("Category name already exists", HttpStatus.CONFLICT),

    // === Cart ===
    CART_NOT_FOUND("Cart not found", HttpStatus.NOT_FOUND),
    CART_ITEM_NOT_FOUND("Item not found in cart", HttpStatus.NOT_FOUND),
    INSUFFICIENT_STOCK("Insufficient stock for requested quantity", HttpStatus.BAD_REQUEST),
    CART_ITEM_MAX_QUANTITY_EXCEEDED("Maximum quantity per item is 99", HttpStatus.BAD_REQUEST),

    // === Wishlist ===
    WISHLIST_ITEM_NOT_FOUND("Item not found in wishlist", HttpStatus.NOT_FOUND),
    PRODUCT_ALREADY_IN_WISHLIST("Product already in wishlist", HttpStatus.CONFLICT),

    // === Address ===
    ADDRESS_NOT_FOUND("Address not found", HttpStatus.NOT_FOUND),
    ADDRESS_LIMIT_EXCEEDED("Maximum 10 addresses allowed per account", HttpStatus.BAD_REQUEST),

    // === Order ===
    CART_EMPTY("Cannot place order with an empty cart", HttpStatus.BAD_REQUEST),
    PRODUCT_NOT_AVAILABLE("Product is not available for purchase", HttpStatus.BAD_REQUEST),
    ORDER_NOT_FOUND("Order not found", HttpStatus.NOT_FOUND),
    ORDER_CANNOT_BE_CANCELLED("Order cannot be cancelled in its current state", HttpStatus.BAD_REQUEST),
    ORDER_STATUS_INVALID("Invalid order status transition", HttpStatus.BAD_REQUEST),
    ORDER_ALREADY_PAID("Order has already been paid", HttpStatus.BAD_REQUEST),
    ORDER_ALREADY_CANCELLED("Order has already been cancelled", HttpStatus.BAD_REQUEST),
    ORDER_PAYMENT_METHOD_INVALID("Order payment method is not supported for this action", HttpStatus.BAD_REQUEST),
    ORDER_PAYMENT_EXPIRED("Order payment has expired", HttpStatus.BAD_REQUEST),

    // === Payment / Webhook ===
    PAYMENT_INTENT_CREATION_FAILED("Failed to create Stripe payment intent", HttpStatus.INTERNAL_SERVER_ERROR),
    PAYMENT_WEBHOOK_SIGNATURE_INVALID("Invalid Stripe webhook signature", HttpStatus.BAD_REQUEST),
    PAYMENT_WEBHOOK_PAYLOAD_INVALID("Invalid Stripe webhook payload", HttpStatus.BAD_REQUEST),

    // === Review ===
    ORDER_NOT_DELIVERED("Only delivered orders can be reviewed", HttpStatus.BAD_REQUEST),
    PRODUCT_NOT_IN_ORDER("Product was not purchased in this order", HttpStatus.BAD_REQUEST),
    REVIEW_ALREADY_EXISTS("You have already reviewed this product for this order", HttpStatus.CONFLICT),
    REVIEW_NOT_FOUND("Review not found", HttpStatus.NOT_FOUND);

    private final String defaultMessage;
    private final HttpStatus httpStatus;

    ErrorCode(String defaultMessage, HttpStatus httpStatus) {
        this.defaultMessage = defaultMessage;
        this.httpStatus = httpStatus;
    }
}
