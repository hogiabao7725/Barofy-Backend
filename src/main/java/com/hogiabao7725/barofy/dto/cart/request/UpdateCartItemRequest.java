package com.hogiabao7725.barofy.dto.cart.request;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

public record UpdateCartItemRequest(
        @NotNull(message = "Quantity is required")
        @Min(value = 1, message = "Quantity must be at least {value}")
        @Max(value = 99, message = "Quantity must not exceed {value}")
        Integer quantity
) {}
