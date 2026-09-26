package com.hogiabao7725.barofy.service.impl;

import com.hogiabao7725.barofy.entity.User;
import com.hogiabao7725.barofy.enums.UserRole;
import com.hogiabao7725.barofy.repository.UserRepository;
import com.hogiabao7725.barofy.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Service
@RequiredArgsConstructor
public class UserServiceImpl implements UserService {

    private final UserRepository userRepository;

    @Override
    @Transactional(readOnly = true)
    public Optional<UserRole> findUserRoleByClerkId(String clerkId) {
        return userRepository.findByClerkId(clerkId)
                .map(User::getRole);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<User> findByClerkId(String clerkId) {
        return userRepository.findByClerkId(clerkId);
    }

    @Override
    @Transactional
    public User save(User user) {
        return userRepository.save(user);
    }

    @Override
    @Transactional
    public long deleteByClerkId(String clerkId) {
        return userRepository.deleteByClerkId(clerkId);
    }
}
