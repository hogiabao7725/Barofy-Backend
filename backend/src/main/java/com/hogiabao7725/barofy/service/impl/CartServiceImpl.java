package com.hogiabao7725.barofy.service.impl;

import com.hogiabao7725.barofy.entity.Cart;
import com.hogiabao7725.barofy.entity.User;
import com.hogiabao7725.barofy.repository.CartItemRepository;
import com.hogiabao7725.barofy.repository.CartRepository;
import com.hogiabao7725.barofy.service.CartService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class CartServiceImpl implements CartService {

    private final CartRepository cartRepository;
    private final CartItemRepository cartItemRepository;

    // APIs

    // Internals
    @Override
    @Transactional
    public void createCartForUser(User user) {
        if (!cartRepository.existsByUserId(user.getId())) {
            Cart cart = Cart.builder()
                    .user(user)
                    .build();
            cartRepository.save(cart);
        }
    }

    @Override
    @Transactional
    public void deleteByUserId(UUID userId) {
        cartRepository.findByUserId(userId)
                .ifPresent(cart -> {
                    cartItemRepository.deleteByCartId(cart.getId());
                    cartRepository.delete(cart);
                });
    }
}
