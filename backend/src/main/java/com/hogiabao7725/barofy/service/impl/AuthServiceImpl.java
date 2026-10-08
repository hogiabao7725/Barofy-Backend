package com.hogiabao7725.barofy.service.impl;

import com.hogiabao7725.barofy.dto.auth.request.LoginRequest;
import com.hogiabao7725.barofy.dto.auth.request.RefreshTokenRequest;
import com.hogiabao7725.barofy.dto.auth.request.RegisterRequest;
import com.hogiabao7725.barofy.dto.auth.response.AuthResponse;
import com.hogiabao7725.barofy.dto.auth.response.RegisterResponse;
import com.hogiabao7725.barofy.dto.auth.response.TokenResponse;
import com.hogiabao7725.barofy.dto.user.response.UserSummaryResponse;
import com.hogiabao7725.barofy.entity.User;
import com.hogiabao7725.barofy.enums.UserRole;
import com.hogiabao7725.barofy.enums.UserStatus;
import com.hogiabao7725.barofy.exception.AppException;
import com.hogiabao7725.barofy.exception.ErrorCode;
import com.hogiabao7725.barofy.mapper.UserMapper;
import com.hogiabao7725.barofy.security.jwt.JwtTokenProvider;
import com.hogiabao7725.barofy.security.jwt.TokenClaims;
import com.hogiabao7725.barofy.security.userdetails.CustomUserDetails;
import com.hogiabao7725.barofy.service.AuthService;
import com.hogiabao7725.barofy.service.CartService;
import com.hogiabao7725.barofy.service.ObjectStorageService;
import com.hogiabao7725.barofy.service.RefreshTokenService;
import com.hogiabao7725.barofy.service.TokenBlacklistService;
import com.hogiabao7725.barofy.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.time.Duration;
import java.util.Objects;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class AuthServiceImpl implements AuthService {

    private static final String DEFAULT_IMAGE_KEY = "default/avatar.svg";

    private final UserService userService;
    private final CartService cartService;
    private final UserMapper userMapper;
    private final PasswordEncoder passwordEncoder;
    private final ObjectStorageService objectStorageService;
    private final AuthenticationManager authenticationManager;
    private final JwtTokenProvider jwtTokenProvider;
    private final RefreshTokenService refreshTokenService;
    private final TokenBlacklistService tokenBlacklistService;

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

        cartService.createCart(user);

        String imageUrl = objectStorageService.getPublicUrl(user.getImageKey());
        return userMapper.toResponse(user, imageUrl);
    }

    @Override
    @Transactional
    public AuthResponse login(LoginRequest request) {
        Authentication authentication = authenticationManager.authenticate(
          new UsernamePasswordAuthenticationToken(request.email(), request.password())
        );

        CustomUserDetails userDetails = (CustomUserDetails) Objects.requireNonNull(authentication.getPrincipal());
        User user = userDetails.getUser();

        TokenClaims claims = new TokenClaims(user.getId(), user.getEmail(), user.getRole().name());
        String accessToken = jwtTokenProvider.generateToken(claims);
        String refreshToken = refreshTokenService.create(user.getId().toString());

        String imageUrl = objectStorageService.getPublicUrl(user.getImageKey());
        TokenResponse tokenResponse = new TokenResponse(accessToken, refreshToken);
        UserSummaryResponse userResponse = userMapper.toSummaryResponse(user, imageUrl);

        return new AuthResponse(tokenResponse, userResponse );
    }

    @Override
    public TokenResponse refresh(RefreshTokenRequest request) {
        String userIdStr = refreshTokenService.getPayload(request.refreshToken())
                .orElseThrow(() -> new AppException(ErrorCode.AUTH_REFRESH_TOKEN_INVALID));

        refreshTokenService.revoke(request.refreshToken());

        UUID userId = UUID.fromString(userIdStr);
        User user = userService.findById(userId)
                .orElseThrow(() -> new AppException(ErrorCode.USER_NOT_FOUND));

        if (user.getStatus() == UserStatus.BANNED) {
            throw new AppException(ErrorCode.AUTH_USER_BANNED);
        }
        if (user.getStatus() == UserStatus.INACTIVE) {
            throw new AppException(ErrorCode.AUTH_USER_INACTIVE);
        }

        TokenClaims claims = new TokenClaims(user.getId(), user.getEmail(), user.getRole().name());
        String newAccessToken = jwtTokenProvider.generateToken(claims);
        String newRefreshToken = refreshTokenService.create(user.getId().toString());

        return new TokenResponse(newAccessToken, newRefreshToken);
    }

    @Override
    public void logout(RefreshTokenRequest request, String accessToken) {
        if (StringUtils.hasText(request.refreshToken())) {
            refreshTokenService.revoke(request.refreshToken());
        }

        if (StringUtils.hasText(accessToken)) {
            Duration remainingTtl = jwtTokenProvider.getRemainingTtl(accessToken);
            if (remainingTtl.isPositive()) {
                tokenBlacklistService.add(accessToken, remainingTtl);
            }
        }
    }
}
