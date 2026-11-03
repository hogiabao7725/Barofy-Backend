package com.hogiabao7725.barofy.service.impl;

import com.hogiabao7725.barofy.dto.wishlist.request.RemoveWishlistItemsRequest;
import com.hogiabao7725.barofy.dto.wishlist.response.WishlistItemResponse;
import com.hogiabao7725.barofy.dto.wishlist.response.WishlistProductResponse;
import com.hogiabao7725.barofy.entity.Product;
import com.hogiabao7725.barofy.entity.User;
import com.hogiabao7725.barofy.entity.WishlistItem;
import com.hogiabao7725.barofy.exception.AppException;
import com.hogiabao7725.barofy.exception.ErrorCode;
import com.hogiabao7725.barofy.mapper.WishlistMapper;
import com.hogiabao7725.barofy.repository.WishlistItemRepository;
import com.hogiabao7725.barofy.service.ObjectStorageService;
import com.hogiabao7725.barofy.service.ProductService;
import com.hogiabao7725.barofy.service.UserService;
import com.hogiabao7725.barofy.service.WishlistService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class WishlistServiceImpl implements WishlistService {

    private final WishlistItemRepository wishlistItemRepository;
    private final ProductService productService;
    private final UserService userService;
    private final ObjectStorageService objectStorageService;
    private final WishlistMapper wishlistMapper;

    @Override
    @Transactional(readOnly = true)
    public List<WishlistItemResponse> getWishlist(UUID userId) {
        return wishlistItemRepository.findAllByUserIdOrderByCreatedAtDesc(userId).stream()
                .map(item -> toItemResponse(item, item.getProduct()))
                .toList();
    }

    @Override
    @Transactional
    public WishlistItemResponse addToWishlist(UUID userId, UUID productId) {
        Product product = productService.getActiveEntityById(productId);

        if (wishlistItemRepository.existsByUserIdAndProductId(userId, productId)) {
            throw new AppException(ErrorCode.PRODUCT_ALREADY_IN_WISHLIST);
        }

        User user = userService.getReferenceById(userId);

        WishlistItem item = WishlistItem.builder()
                .user(user)
                .product(product)
                .build();

        WishlistItem savedItem = wishlistItemRepository.save(item);

        return toItemResponse(savedItem, product);
    }

    @Override
    @Transactional
    public void removeItemsFromWishlist(UUID userId, RemoveWishlistItemsRequest request) {
        if (request.productIds() == null || request.productIds().isEmpty()) {
            return;
        }
        wishlistItemRepository.deleteAllByUserIdAndProductIdIn(userId, request.productIds());
    }

    @Override
    @Transactional
    public void removeFromWishlist(UUID userId, UUID productId) {
        wishlistItemRepository.deleteByUserIdAndProductId(userId, productId);
    }

    @Override
    @Transactional
    public void clearWishlist(UUID userId) {
        wishlistItemRepository.deleteAllByUserId(userId);
    }

    private WishlistItemResponse toItemResponse(WishlistItem item, Product product) {
        String imageUrl = objectStorageService.getPublicUrl(product.getThumbnailKey());
        boolean isAvailable = product.isActive() && product.getCategory().isActive();
        WishlistProductResponse productResponse = wishlistMapper.toProductResponse(product, imageUrl, isAvailable);
        return new WishlistItemResponse(item.getId(), item.getCreatedAt(), productResponse);
    }
}
