package com.hogiabao7725.barofy.controller;

import com.hogiabao7725.barofy.dto.auth.request.LoginRequest;
import com.hogiabao7725.barofy.dto.auth.request.RefreshTokenRequest;
import com.hogiabao7725.barofy.dto.auth.request.RegisterRequest;
import com.hogiabao7725.barofy.dto.auth.response.AuthResponse;
import com.hogiabao7725.barofy.dto.auth.response.RegisterResponse;
import com.hogiabao7725.barofy.dto.auth.response.TokenResponse;
import com.hogiabao7725.barofy.dto.common.ApiResponse;
import com.hogiabao7725.barofy.service.AuthService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;

    @PostMapping("/register")
    @ResponseStatus(HttpStatus.CREATED)
    public ApiResponse<RegisterResponse> register(@Valid @RequestBody RegisterRequest request) {
        RegisterResponse response = authService.register(request);
        return ApiResponse.success("Registration successful", response);
    }

    @PostMapping("/login")
    public ApiResponse<AuthResponse> login(@Valid @RequestBody LoginRequest request) {
        AuthResponse response = authService.login(request);
        return ApiResponse.success("Login successful", response);
    }

    @PostMapping("/refresh")
    public ApiResponse<TokenResponse> refresh(@Valid @RequestBody RefreshTokenRequest request) {
        TokenResponse response = authService.refresh(request);
        return ApiResponse.success("Refresh token successful", response);
    }
}
