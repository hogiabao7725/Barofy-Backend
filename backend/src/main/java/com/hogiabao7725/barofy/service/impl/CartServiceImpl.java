package com.hogiabao7725.barofy.service.impl;

import com.hogiabao7725.barofy.repository.CartItemRepository;
import com.hogiabao7725.barofy.repository.CartRepository;
import com.hogiabao7725.barofy.service.CartService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class CartServiceImpl implements CartService {

    private final CartRepository cartRepository;
    private final CartItemRepository cartItemRepository;


}
