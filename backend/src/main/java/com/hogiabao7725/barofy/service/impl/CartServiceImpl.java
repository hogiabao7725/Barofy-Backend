package com.hogiabao7725.barofy.service.impl;

import com.hogiabao7725.barofy.entity.Cart;
import com.hogiabao7725.barofy.entity.User;
import com.hogiabao7725.barofy.repository.CartRepository;
import com.hogiabao7725.barofy.service.CartService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class CartServiceImpl implements CartService {

    private final CartRepository cartRepository;

    @Override
    @Transactional
    public void createCart(User user) {
        Cart cart = Cart.builder()
                .user(user)
                .build();
        cartRepository.save(cart);
    }
}
