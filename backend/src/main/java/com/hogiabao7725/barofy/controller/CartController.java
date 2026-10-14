package com.hogiabao7725.barofy.controller;

import com.hogiabao7725.barofy.dto.cart.request.AddToCartRequest;
import com.hogiabao7725.barofy.dto.cart.request.UpdateCartItemRequest;
import com.hogiabao7725.barofy.dto.cart.response.CartResponse;
import com.hogiabao7725.barofy.dto.common.ApiResponse;
import com.hogiabao7725.barofy.exception.ErrorCode;
import com.hogiabao7725.barofy.security.jwt.UserPrincipal;
import com.hogiabao7725.barofy.service.CartService;
import com.hogiabao7725.barofy.util.IdParser;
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

    @PatchMapping("/items/{productId}")
    public ApiResponse<CartResponse> updateCartItemQuantity(
            @AuthenticationPrincipal UserPrincipal principal,
            @PathVariable String productId,
            @Valid @RequestBody UpdateCartItemRequest request
    ) {
        UUID parsedProductId = IdParser.parseUuid(productId, ErrorCode.PRODUCT_NOT_FOUND);
        CartResponse response = cartService.updateCartItemQuantity(principal.id(), parsedProductId, request);
        return ApiResponse.success("Cart item updated successfully", response);
    }

    @DeleteMapping("/items/{productId}")
    public ApiResponse<CartResponse> removeItemFromCart(
            @AuthenticationPrincipal UserPrincipal principal,
            @PathVariable String productId
    ) {
        UUID parsedProductId = IdParser.parseUuid(productId, ErrorCode.PRODUCT_NOT_FOUND);
        CartResponse response = cartService.removeItemFromCart(principal.id(), parsedProductId);
        return ApiResponse.success("Item removed from cart successfully", response);
    }

    @DeleteMapping
    public ApiResponse<CartResponse> clearCart(
            @AuthenticationPrincipal UserPrincipal principal
    ) {
        CartResponse response = cartService.clearCart(principal.id());
        return ApiResponse.success("Cart cleared successfully", response);
    }
}
