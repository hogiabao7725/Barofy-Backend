package com.hogiabao7725.barofy.service;

import com.hogiabao7725.barofy.dto.cart.request.AddToCartRequest;
import com.hogiabao7725.barofy.dto.cart.response.CartResponse;
import com.hogiabao7725.barofy.entity.User;

import java.util.UUID;

public interface CartService {

    // APIs
    CartResponse getCart(UUID userId);

    CartResponse addItemToCart(UUID userId, AddToCartRequest request);

    // Internals
    void createCart(User user);
}
