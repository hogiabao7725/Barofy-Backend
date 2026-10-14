package com.hogiabao7725.barofy.dto.order.request;

import com.hogiabao7725.barofy.enums.PaymentMethod;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;

import java.util.List;
import java.util.UUID;

public record CreateOrderRequest(
        @NotNull(message = "Shipping address ID is required")
        UUID addressId,

        @NotNull(message = "Payment method is required")
        PaymentMethod paymentMethod,

        @NotEmpty(message = "Cart item IDs must not be empty")
        List<@NotNull(message = "Cart item ID must not be null") UUID> cartItemIds
) {}
