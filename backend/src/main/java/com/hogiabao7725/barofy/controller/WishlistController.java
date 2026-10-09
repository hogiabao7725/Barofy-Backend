package com.hogiabao7725.barofy.controller;

import com.hogiabao7725.barofy.dto.common.ApiResponse;
import com.hogiabao7725.barofy.dto.wishlist.response.WishlistCheckResponse;
import com.hogiabao7725.barofy.dto.wishlist.response.WishlistItemResponse;
import com.hogiabao7725.barofy.exception.ErrorCode;
import com.hogiabao7725.barofy.security.jwt.UserPrincipal;
import com.hogiabao7725.barofy.service.WishlistService;
import com.hogiabao7725.barofy.util.IdParser;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/wishlist")
@RequiredArgsConstructor
public class WishlistController {

    private final WishlistService wishlistService;

    @GetMapping
    public ApiResponse<List<WishlistItemResponse>> getWishlist(
            @AuthenticationPrincipal UserPrincipal principal
    ) {
        List<WishlistItemResponse> response = wishlistService.getWishlist(principal.id());
        return ApiResponse.success("Wishlist fetched successfully", response);
    }

    @PostMapping("/{productId}")
    public ApiResponse<WishlistItemResponse> addToWishlist(
            @AuthenticationPrincipal UserPrincipal principal,
            @PathVariable String productId
    ) {
        UUID parsedProductId = IdParser.parseUuid(productId, ErrorCode.PRODUCT_NOT_FOUND);
        WishlistItemResponse response = wishlistService.addToWishlist(principal.id(), parsedProductId);
        return ApiResponse.success("Product added to wishlist successfully", response);
    }

    @GetMapping("/{productId}/check")
    public ApiResponse<WishlistCheckResponse> checkWishlist(
            @AuthenticationPrincipal UserPrincipal principal,
            @PathVariable String productId
    ) {
        UUID parsedProductId = IdParser.parseUuid(productId, ErrorCode.PRODUCT_NOT_FOUND);
        WishlistCheckResponse response = wishlistService.checkWishlist(principal.id(), parsedProductId);
        return ApiResponse.success("Wishlist status checked successfully", response);
    }

    @DeleteMapping("/{productId}")
    public ApiResponse<Void> removeFromWishlist(
            @AuthenticationPrincipal UserPrincipal principal,
            @PathVariable String productId
    ) {
        UUID parsedProductId = IdParser.parseUuid(productId, ErrorCode.PRODUCT_NOT_FOUND);
        wishlistService.removeFromWishlist(principal.id(), parsedProductId);
        return ApiResponse.success("Product removed from wishlist successfully");
    }

    @DeleteMapping
    public ApiResponse<Void> clearWishlist(
            @AuthenticationPrincipal UserPrincipal principal
    ) {
        wishlistService.clearWishlist(principal.id());
        return ApiResponse.success("Wishlist cleared successfully");
    }
}
