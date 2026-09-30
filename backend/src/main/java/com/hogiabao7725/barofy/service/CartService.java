package com.hogiabao7725.barofy.service;

import com.hogiabao7725.barofy.entity.User;

import java.util.UUID;

public interface CartService {

    // APIs

    // Internals
    void createCartForUser(User user);

    void deleteByUserId(UUID userId);
}
