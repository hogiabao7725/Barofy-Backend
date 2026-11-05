package com.hogiabao7725.barofy.service;

import com.hogiabao7725.barofy.dto.cart.request.AddToCartRequest;
import com.hogiabao7725.barofy.dto.cart.request.GetSelectedCartItemsRequest;
import com.hogiabao7725.barofy.dto.cart.request.RemoveCartItemsRequest;
import com.hogiabao7725.barofy.dto.cart.request.UpdateCartItemRequest;
import com.hogiabao7725.barofy.dto.cart.response.CartResponse;
import com.hogiabao7725.barofy.entity.CartItem;
import com.hogiabao7725.barofy.entity.User;

import java.util.List;
import java.util.UUID;

public interface CartService {

    // APIs
    CartResponse getCart(UUID userId);

    CartResponse addItemToCart(UUID userId, AddToCartRequest request);

    CartResponse updateCartItemQuantity(UUID userId, UUID productId, UpdateCartItemRequest request);

    CartResponse removeItemFromCart(UUID userId, UUID productId);

    CartResponse removeItemsFromCart(UUID userId, RemoveCartItemsRequest request);

    CartResponse clearCart(UUID userId);

    CartResponse getSelectedCartItems(UUID userId, GetSelectedCartItemsRequest request);

    // Internals
    void createCart(User user);

    List<CartItem> getCartItemsForCheckout(UUID userId, List<UUID> cartItemIds);

    void removePurchasedItems(UUID userId, List<UUID> cartItemIds);
}
