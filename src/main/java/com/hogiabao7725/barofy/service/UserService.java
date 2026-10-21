package com.hogiabao7725.barofy.service;

import com.hogiabao7725.barofy.entity.User;

import java.util.Optional;
import java.util.UUID;

public interface UserService {

    // Internals
    boolean existsByEmail(String email);

    Optional<User> findByEmail(String email);

    Optional<User> findById(UUID id);

    User getReferenceById(UUID id);

    User save(User user);
}
