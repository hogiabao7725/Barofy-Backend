package com.hogiabao7725.barofy.dto.wishlist.response;

import java.math.BigDecimal;
import java.util.UUID;

public record WishlistProductResponse(
    UUID id,
    String name,
    String imageUrl,
    BigDecimal price,
    Integer stock,
    boolean isAvailable,
    WishlistCategoryResponse category
) {}
