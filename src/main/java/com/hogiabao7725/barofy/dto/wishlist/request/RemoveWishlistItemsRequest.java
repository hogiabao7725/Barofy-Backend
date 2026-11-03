package com.hogiabao7725.barofy.dto.wishlist.request;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;

import java.util.List;
import java.util.UUID;

public record RemoveWishlistItemsRequest(
        @NotEmpty(message = "Product IDs list must not be empty")
        List<@NotNull(message = "Product ID must not be null") UUID> productIds
) {}
