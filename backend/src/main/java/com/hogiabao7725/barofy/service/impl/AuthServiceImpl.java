package com.hogiabao7725.barofy.service.impl;

import com.hogiabao7725.barofy.dto.auth.request.RegisterRequest;
import com.hogiabao7725.barofy.dto.auth.response.RegisterResponse;
import com.hogiabao7725.barofy.entity.User;
import com.hogiabao7725.barofy.enums.UserRole;
import com.hogiabao7725.barofy.enums.UserStatus;
import com.hogiabao7725.barofy.exception.AppException;
import com.hogiabao7725.barofy.exception.ErrorCode;
import com.hogiabao7725.barofy.mapper.UserMapper;
import com.hogiabao7725.barofy.service.AuthService;
import com.hogiabao7725.barofy.service.ObjectStorageService;
import com.hogiabao7725.barofy.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class AuthServiceImpl implements AuthService {

    private static final String DEFAULT_IMAGE_KEY = "default/avatar.svg";

    private final UserService userService;
    private final UserMapper userMapper;
    private final PasswordEncoder passwordEncoder;
    private final ObjectStorageService objectStorageService;

    @Override
    @Transactional
    public RegisterResponse register(RegisterRequest request) {
        if (userService.existsByEmail(request.email())) {
            throw new AppException(ErrorCode.AUTH_EMAIL_ALREADY_EXISTS);
        }

        // Create a new account
        User user = userMapper.toEntity(request);
        user.setPasswordHash(passwordEncoder.encode(request.password()));
        user.setImageKey(DEFAULT_IMAGE_KEY);
        user.setRole(UserRole.ROLE_CUSTOMER);
        user.setStatus(UserStatus.ACTIVE);

        userService.save(user);

        String imageUrl = objectStorageService.getPublicUrl(user.getImageKey());
        return userMapper.toResponse(user, imageUrl);
    }
}
