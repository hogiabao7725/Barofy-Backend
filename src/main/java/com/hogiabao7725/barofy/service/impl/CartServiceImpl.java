package com.hogiabao7725.barofy.service.impl;

import com.hogiabao7725.barofy.dto.cart.request.AddToCartRequest;
import com.hogiabao7725.barofy.dto.cart.request.GetSelectedCartItemsRequest;
import com.hogiabao7725.barofy.dto.cart.request.RemoveCartItemsRequest;
import com.hogiabao7725.barofy.dto.cart.request.UpdateCartItemRequest;
import com.hogiabao7725.barofy.dto.cart.response.CartItemResponse;
import com.hogiabao7725.barofy.dto.cart.response.CartProductResponse;
import com.hogiabao7725.barofy.dto.cart.response.CartResponse;
import com.hogiabao7725.barofy.entity.Cart;
import com.hogiabao7725.barofy.entity.CartItem;
import com.hogiabao7725.barofy.entity.Product;
import com.hogiabao7725.barofy.entity.User;
import com.hogiabao7725.barofy.exception.AppException;
import com.hogiabao7725.barofy.exception.ErrorCode;
import com.hogiabao7725.barofy.mapper.CartMapper;
import com.hogiabao7725.barofy.repository.CartItemRepository;
import com.hogiabao7725.barofy.repository.CartRepository;
import com.hogiabao7725.barofy.service.CartService;
import com.hogiabao7725.barofy.service.ObjectStorageService;
import com.hogiabao7725.barofy.service.ProductService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class CartServiceImpl implements CartService {

    private static final int MAX_ITEM_QUANTITY = 99;

    private final CartRepository cartRepository;
    private final CartItemRepository cartItemRepository;
    private final ProductService productService;
    private final ObjectStorageService objectStorageService;
    private final CartMapper cartMapper;

    @Override
    @Transactional
    public void createCart(User user) {
        Cart cart = Cart.builder()
                .user(user)
                .build();
        cartRepository.save(cart);
    }

    @Override
    @Transactional(readOnly = true)
    public CartResponse getCart(UUID userId) {
        Cart cart = cartRepository.findByUserId(userId)
                .orElseThrow(() -> new AppException(ErrorCode.CART_NOT_FOUND));

        return buildCartResponse(cart.getId());
    }

    @Override
    @Transactional
    public CartResponse addItemToCart(UUID userId, AddToCartRequest request) {
        Cart cart = cartRepository.findByUserId(userId)
                .orElseThrow(() -> new AppException(ErrorCode.CART_NOT_FOUND));

        UUID productId = request.productId();
        Product product = productService.getActiveEntityById(productId);

        cartItemRepository.findByCartIdAndProductId(cart.getId(), productId)
                .ifPresentOrElse(
                        existingItem -> {
                            int targetQuantity = existingItem.getQuantity() + request.quantity();
                            validateQuantity(targetQuantity, product.getStock());
                            existingItem.increaseQuantity(request.quantity());
                        },
                        () -> {
                            validateQuantity(request.quantity(), product.getStock());
                            CartItem newItem = CartItem.builder()
                                    .cart(cart)
                                    .product(product)
                                    .quantity(request.quantity())
                                    .build();
                            cartItemRepository.save(newItem);
                        }
                );

        return buildCartResponse(cart.getId());
    }

    @Override
    @Transactional
    public CartResponse updateCartItemQuantity(UUID userId, UUID productId, UpdateCartItemRequest request) {
        Cart cart = cartRepository.findByUserId(userId)
                .orElseThrow(() -> new AppException(ErrorCode.CART_NOT_FOUND));

        CartItem item = cartItemRepository.findWithProductByCartIdAndProductId(cart.getId(), productId)
                .orElseThrow(() -> new AppException(ErrorCode.CART_ITEM_NOT_FOUND));

        validateQuantity(request.quantity(), item.getProduct().getStock());

        item.updateQuantity(request.quantity());

        return buildCartResponse(cart.getId());
    }

    @Override
    @Transactional
    public CartResponse removeItemFromCart(UUID userId, UUID productId) {
        Cart cart = cartRepository.findByUserId(userId)
                .orElseThrow(() -> new AppException(ErrorCode.CART_NOT_FOUND));

        CartItem item = cartItemRepository.findByCartIdAndProductId(cart.getId(), productId)
                .orElseThrow(() -> new AppException(ErrorCode.CART_ITEM_NOT_FOUND));

        cartItemRepository.delete(item);

        return buildCartResponse(cart.getId());
    }

    @Override
    @Transactional
    public CartResponse removeItemsFromCart(UUID userId, RemoveCartItemsRequest request) {
        Cart cart = cartRepository.findByUserId(userId)
                .orElseThrow(() -> new AppException(ErrorCode.CART_NOT_FOUND));

        cartItemRepository.deleteAllByCartIdAndProductIdIn(cart.getId(), request.productIds());

        return buildCartResponse(cart.getId());
    }

    @Override
    @Transactional
    public CartResponse clearCart(UUID userId) {
        Cart cart = cartRepository.findByUserId(userId)
                .orElseThrow(() -> new AppException(ErrorCode.CART_NOT_FOUND));

        cartItemRepository.deleteAllByCartId(cart.getId());

        return new CartResponse(cart.getId(), 0, BigDecimal.ZERO, List.of());
    }

    @Override
    @Transactional(readOnly = true)
    public CartResponse getSelectedCartItems(UUID userId, GetSelectedCartItemsRequest request) {
        List<CartItem> items = getCartItemsForCheckout(userId, request.cartItemIds());
        UUID cartId = items.getFirst().getCart().getId();
        return buildCartResponseFromItems(cartId, items);
    }

    private void validateQuantity(int quantity, int stock) {
        if (quantity > MAX_ITEM_QUANTITY) {
            throw new AppException(ErrorCode.CART_ITEM_MAX_QUANTITY_EXCEEDED);
        }
        if (quantity > stock) {
            throw new AppException(ErrorCode.INSUFFICIENT_STOCK);
        }
    }

    private CartResponse buildCartResponse(UUID cartId) {
        List<CartItem> items = cartItemRepository.findAllByCartIdWithProduct(cartId);
        return buildCartResponseFromItems(cartId, items);
    }

    private CartResponse buildCartResponseFromItems(UUID cartId, List<CartItem> items) {
        int totalQuantity = 0;
        BigDecimal totalPrice = BigDecimal.ZERO;
        List<CartItemResponse> itemResponses = new ArrayList<>(items.size());

        for (CartItem item : items) {
            CartItemResponse response = toItemResponse(item);
            if (response.isAvailable()) {
                totalQuantity += response.quantity();
                totalPrice = totalPrice.add(response.subtotal());
            }
            itemResponses.add(response);
        }

        return new CartResponse(cartId, totalQuantity, totalPrice, itemResponses);
    }

    private CartItemResponse toItemResponse(CartItem item) {
        Product product = item.getProduct();
        BigDecimal subtotal = product.getPrice().multiply(BigDecimal.valueOf(item.getQuantity()));

        boolean isAvailable = product.isActive()
                && product.getCategory().isActive()
                && product.getStock() >= item.getQuantity();

        String imageUrl = objectStorageService.getPublicUrl(product.getThumbnailKey());
        CartProductResponse productResponse = cartMapper.toProductResponse(product, imageUrl);

        return new CartItemResponse(item.getId(), item.getQuantity(), subtotal, isAvailable, productResponse);
    }

    @Override
    @Transactional(readOnly = true)
    public List<CartItem> getCartItemsForCheckout(UUID userId, List<UUID> cartItemIds) {
        if (cartItemIds == null || cartItemIds.isEmpty()) {
            throw new AppException(ErrorCode.CART_EMPTY);
        }

        Set<UUID> uniqueItemIds = new HashSet<>(cartItemIds);
        List<CartItem> selectedItems = cartItemRepository.findAllSelectedForCheckout(userId, uniqueItemIds);

        if (selectedItems.size() != uniqueItemIds.size()) {
            throw new AppException(ErrorCode.CART_ITEM_NOT_FOUND);
        }

        return selectedItems;
    }

    @Override
    @Transactional
    public void removePurchasedItems(UUID userId, List<UUID> cartItemIds) {
        cartItemRepository.deleteAllByIdInAndUserId(cartItemIds, userId);
    }
}
