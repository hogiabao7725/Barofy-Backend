package com.hogiabao7725.barofy.service;

import com.hogiabao7725.barofy.dto.wishlist.request.RemoveWishlistItemsRequest;
import com.hogiabao7725.barofy.dto.wishlist.response.WishlistItemResponse;

import java.util.List;
import java.util.UUID;

public interface WishlistService {

    List<WishlistItemResponse> getWishlist(UUID userId);

    WishlistItemResponse addToWishlist(UUID userId, UUID productId);

    void removeFromWishlist(UUID userId, UUID productId);

    void removeItemsFromWishlist(UUID userId, RemoveWishlistItemsRequest request);

    void clearWishlist(UUID userId);
}
