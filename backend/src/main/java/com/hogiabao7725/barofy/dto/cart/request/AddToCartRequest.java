package com.hogiabao7725.barofy.dto.cart.request;

import com.hogiabao7725.barofy.util.StringNormalizer;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record AddToCartRequest(
        @NotBlank(message = "Product ID must not be blank")
        String productId,

        @NotNull(message = "Quantity is required")
        @Min(value = 1, message = "Quantity must be at least {value}")
        @Max(value = 99, message = "Quantity must not exceed {value}")
        Integer quantity
) {
    public AddToCartRequest {
        productId = StringNormalizer.trimToNull(productId);
    }
}
