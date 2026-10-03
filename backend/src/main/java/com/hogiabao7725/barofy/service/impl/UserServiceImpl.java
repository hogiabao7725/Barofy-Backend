package com.hogiabao7725.barofy.service.impl;

import com.hogiabao7725.barofy.entity.User;
import com.hogiabao7725.barofy.repository.UserRepository;
import com.hogiabao7725.barofy.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class UserServiceImpl implements UserService {

    private final UserRepository userRepository;

    @Override
    public boolean existsByEmail(String email) {
        return userRepository.existsByEmail(email);
    }

    @Override
    @Transactional
    public User save(User user) {
        return userRepository.save(user);
    }
}
