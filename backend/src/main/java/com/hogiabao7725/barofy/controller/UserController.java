package com.hogiabao7725.barofy.controller;

import com.hogiabao7725.barofy.dto.common.ApiResponse;
import com.hogiabao7725.barofy.dto.response.UserDetailResponse;
import com.hogiabao7725.barofy.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/users")
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;

    @GetMapping("/profile")
    public ApiResponse<UserDetailResponse> getMyProfile(Authentication authentication) {
        String clerkId = authentication.getName();
        UserDetailResponse profile = userService.getProfileByClerkId(clerkId);
        return ApiResponse.success("User profile retrieved successfully", profile);
    }
}
