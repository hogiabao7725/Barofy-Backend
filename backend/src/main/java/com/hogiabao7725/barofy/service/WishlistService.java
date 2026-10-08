package com.hogiabao7725.barofy.service;

import com.hogiabao7725.barofy.dto.wishlist.response.WishlistItemResponse;

import java.util.UUID;

public interface WishlistService {

    WishlistItemResponse addToWishlist(UUID userId, UUID productId);
}
