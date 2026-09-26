package com.hogiabao7725.barofy.service;

import com.hogiabao7725.barofy.enums.UserRole;

import java.util.Optional;

public interface UserService {

    Optional<UserRole> findUserRoleByClerkId(String clerkId);
}
