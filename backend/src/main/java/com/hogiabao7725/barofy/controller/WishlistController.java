package com.hogiabao7725.barofy.controller;

import com.hogiabao7725.barofy.dto.common.ApiResponse;
import com.hogiabao7725.barofy.dto.wishlist.response.WishlistItemResponse;
import com.hogiabao7725.barofy.exception.ErrorCode;
import com.hogiabao7725.barofy.security.jwt.UserPrincipal;
import com.hogiabao7725.barofy.service.WishlistService;
import com.hogiabao7725.barofy.util.IdParser;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

@RestController
@RequestMapping("/wishlist")
@RequiredArgsConstructor
public class WishlistController {

    private final WishlistService wishlistService;

    @PostMapping("/{productId}")
    public ApiResponse<WishlistItemResponse> addToWishlist(
            @AuthenticationPrincipal UserPrincipal principal,
            @PathVariable String productId
    ) {
        UUID parsedProductId = IdParser.parseUuid(productId, ErrorCode.PRODUCT_NOT_FOUND);
        WishlistItemResponse response = wishlistService.addToWishlist(principal.id(), parsedProductId);
        return ApiResponse.success("Product added to wishlist successfully", response);
    }
}
