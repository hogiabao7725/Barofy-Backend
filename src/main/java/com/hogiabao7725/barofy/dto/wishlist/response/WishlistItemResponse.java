package com.hogiabao7725.barofy.dto.wishlist.response;

import java.time.Instant;
import java.util.UUID;

public record WishlistItemResponse(
    UUID id,
    Instant addedAt,
    WishlistProductResponse product
) {}
