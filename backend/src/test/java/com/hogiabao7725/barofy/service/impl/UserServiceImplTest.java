package com.hogiabao7725.barofy.service.impl;

import com.hogiabao7725.barofy.dto.response.UserDetailResponse;
import com.hogiabao7725.barofy.entity.User;
import com.hogiabao7725.barofy.enums.UserRole;
import com.hogiabao7725.barofy.exception.AppException;
import com.hogiabao7725.barofy.exception.ErrorCode;
import com.hogiabao7725.barofy.mapper.UserMapper;
import com.hogiabao7725.barofy.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Instant;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UserServiceImplTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private UserMapper userMapper;

    private UserServiceImpl userService;

    @BeforeEach
    void setUp() {
        userService = new UserServiceImpl(userRepository, userMapper);
    }

    // --- Test Cases ---

    @Test
    void getProfileByClerkId_shouldReturnUserDetailResponse_whenUserExists() {
        // Arrange
        String clerkId = "user_clerk_123";
        UUID userId = UUID.randomUUID();
        Instant now = Instant.now();

        User user = User.builder()
                .id(userId)
                .clerkId(clerkId)
                .email("user@barofy.com")
                .name("Bao Ho")
                .imageUrl("https://img.clerk.com/avatar.png")
                .role(UserRole.ROLE_CUSTOMER)
                .build();

        UserDetailResponse expectedResponse = new UserDetailResponse(
                userId.toString(),
                clerkId,
                "user@barofy.com",
                "Bao Ho",
                "https://img.clerk.com/avatar.png",
                UserRole.ROLE_CUSTOMER,
                now,
                now
        );

        when(userRepository.findByClerkId(clerkId)).thenReturn(Optional.of(user));
        when(userMapper.toUserDetailResponse(user)).thenReturn(expectedResponse);

        // Act
        UserDetailResponse result = userService.getProfileByClerkId(clerkId);

        // Assert
        assertThat(result).isNotNull();
        assertThat(result.id()).isEqualTo(userId.toString());
        assertThat(result.clerkId()).isEqualTo(clerkId);
        assertThat(result.email()).isEqualTo("user@barofy.com");
        assertThat(result.name()).isEqualTo("Bao Ho");
        assertThat(result.role()).isEqualTo(UserRole.ROLE_CUSTOMER);

        verify(userRepository).findByClerkId(clerkId);
        verify(userMapper).toUserDetailResponse(user);
    }

    @Test
    void getProfileByClerkId_shouldThrowAppException_whenUserNotFound() {
        // Arrange
        String clerkId = "user_non_existent";

        when(userRepository.findByClerkId(clerkId)).thenReturn(Optional.empty());

        // Act & Assert
        assertThatThrownBy(() -> userService.getProfileByClerkId(clerkId))
                .isInstanceOf(AppException.class)
                .extracting("errorCode")
                .isEqualTo(ErrorCode.USER_NOT_FOUND);

        verify(userRepository).findByClerkId(clerkId);
        verifyNoInteractions(userMapper);
    }
}
