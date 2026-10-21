package com.hogiabao7725.barofy.dto.wishlist.response;

import java.util.UUID;

public record WishlistCheckResponse(
        UUID productId,
        boolean inWishlist
) {}
