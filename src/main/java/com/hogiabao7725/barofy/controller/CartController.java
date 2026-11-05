package com.hogiabao7725.barofy.controller;

import com.hogiabao7725.barofy.dto.cart.request.AddToCartRequest;
import com.hogiabao7725.barofy.dto.cart.request.GetSelectedCartItemsRequest;
import com.hogiabao7725.barofy.dto.cart.request.RemoveCartItemsRequest;
import com.hogiabao7725.barofy.dto.cart.request.UpdateCartItemRequest;
import com.hogiabao7725.barofy.dto.cart.response.CartResponse;
import com.hogiabao7725.barofy.dto.common.ApiResponse;
import com.hogiabao7725.barofy.security.jwt.UserPrincipal;
import com.hogiabao7725.barofy.service.CartService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

@RestController
@RequestMapping("/cart")
@RequiredArgsConstructor
public class CartController {

    private final CartService cartService;

    @GetMapping
    public ApiResponse<CartResponse> getCart(
            @AuthenticationPrincipal UserPrincipal principal
    ) {
        CartResponse response = cartService.getCart(principal.id());
        return ApiResponse.success("Cart fetched successfully", response);
    }

    @PostMapping("/items")
    public ApiResponse<CartResponse> addItemToCart(
            @AuthenticationPrincipal UserPrincipal principal,
            @Valid @RequestBody AddToCartRequest request
    ) {
        CartResponse response = cartService.addItemToCart(principal.id(), request);
        return ApiResponse.success("Item added to cart successfully", response);
    }

    @PostMapping("/selected-items")
    public ApiResponse<CartResponse> getSelectedCartItems(
            @AuthenticationPrincipal UserPrincipal principal,
            @Valid @RequestBody GetSelectedCartItemsRequest request
    ) {
        CartResponse response = cartService.getSelectedCartItems(principal.id(), request);
        return ApiResponse.success("Selected cart items retrieved successfully", response);
    }

    @PatchMapping("/items/{productId}")
    public ApiResponse<CartResponse> updateCartItemQuantity(
            @AuthenticationPrincipal UserPrincipal principal,
            @PathVariable UUID productId,
            @Valid @RequestBody UpdateCartItemRequest request
    ) {
        CartResponse response = cartService.updateCartItemQuantity(principal.id(), productId, request);
        return ApiResponse.success("Cart item updated successfully", response);
    }

    @DeleteMapping("/items/{productId}")
    public ApiResponse<CartResponse> removeItemFromCart(
            @AuthenticationPrincipal UserPrincipal principal,
            @PathVariable UUID productId
    ) {
        CartResponse response = cartService.removeItemFromCart(principal.id(), productId);
        return ApiResponse.success("Item removed from cart successfully", response);
    }

    @DeleteMapping("/items")
    public ApiResponse<CartResponse> removeItemsFromCart(
            @AuthenticationPrincipal UserPrincipal principal,
            @Valid @RequestBody RemoveCartItemsRequest request
    ) {
        CartResponse response = cartService.removeItemsFromCart(principal.id(), request);
        return ApiResponse.success("Items removed from cart successfully", response);
    }

    @DeleteMapping
    public ApiResponse<CartResponse> clearCart(
            @AuthenticationPrincipal UserPrincipal principal
    ) {
        CartResponse response = cartService.clearCart(principal.id());
        return ApiResponse.success("Cart cleared successfully", response);
    }
}
