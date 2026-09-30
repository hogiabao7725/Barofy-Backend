package com.hogiabao7725.barofy.service;

import com.hogiabao7725.barofy.entity.Cart;
import com.hogiabao7725.barofy.entity.User;

import java.util.Optional;
import java.util.UUID;

public interface CartService {

    // APIs

    // Internals
    void createCartForUser(User user);
}
