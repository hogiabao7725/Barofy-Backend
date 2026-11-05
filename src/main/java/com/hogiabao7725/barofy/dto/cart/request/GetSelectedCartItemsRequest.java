package com.hogiabao7725.barofy.dto.cart.request;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;

import java.util.List;
import java.util.UUID;

public record GetSelectedCartItemsRequest(
        @NotEmpty(message = "Cart item IDs list must not be empty")
        List<@NotNull(message = "Cart item ID must not be null") UUID> cartItemIds
) {}
