package com.hogiabao7725.barofy.service;

import com.hogiabao7725.barofy.entity.User;
import com.hogiabao7725.barofy.enums.UserRole;

import java.util.Optional;

public interface UserService {

    // APIs

    // Internal
    Optional<UserRole> findUserRoleByClerkId(String clerkId);

    Optional<User> findByClerkId(String clerkId);

    User save(User user);

    long deleteByClerkId(String clerkId);
}
