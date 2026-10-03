package com.hogiabao7725.barofy.service;

import com.hogiabao7725.barofy.entity.User;

import java.util.Optional;

public interface UserService {

    // Internals
    boolean existsByEmail(String email);

    Optional<User> findByEmail(String email);

    User save(User user);
}
