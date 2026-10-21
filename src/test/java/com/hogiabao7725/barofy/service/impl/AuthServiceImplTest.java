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
import com.hogiabao7725.barofy.service.CartService;
import com.hogiabao7725.barofy.service.ObjectStorageService;
import com.hogiabao7725.barofy.service.RefreshTokenService;
import com.hogiabao7725.barofy.service.TokenBlacklistService;
import com.hogiabao7725.barofy.service.UserService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.time.Duration;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AuthServiceImplTest {

    @Mock
    private UserService userService;

    @Mock
    private CartService cartService;

    @Mock
    private UserMapper userMapper;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private ObjectStorageService objectStorageService;

    @Mock
    private AuthenticationManager authenticationManager;

    @Mock
    private JwtTokenProvider jwtTokenProvider;

    @Mock
    private RefreshTokenService refreshTokenService;

    @Mock
    private TokenBlacklistService tokenBlacklistService;

    @InjectMocks
    private AuthServiceImpl authService;

    private User sampleUser;
    private final UUID userId = UUID.randomUUID();
    private final String email = "test@example.com";
    private final String rawPassword = "password123";
    private final String encodedPassword = "encodedPassword123";

    @BeforeEach
    void setUp() {
        sampleUser = User.builder()
                .id(userId)
                .email(email)
                .name("Test User")
                .passwordHash(encodedPassword)
                .role(UserRole.ROLE_CUSTOMER)
                .status(UserStatus.ACTIVE)
                .imageKey("default/avatar.svg")
                .build();
    }

    // ==========================================
    // Register Tests
    // ==========================================
    @Nested
    @DisplayName("register()")
    class RegisterTests {

        private final RegisterRequest registerRequest = new RegisterRequest(
                email,
                rawPassword,
                "Test User"
        );

        @Test
        @DisplayName("Should successfully register a new user")
        void register_WhenValidRequest_ShouldReturnRegisterResponse() {
            // Arrange
            when(userService.existsByEmail(email)).thenReturn(false);
            when(userMapper.toEntity(registerRequest)).thenReturn(new User());
            when(passwordEncoder.encode(rawPassword)).thenReturn(encodedPassword);
            when(objectStorageService.getPublicUrl(any())).thenReturn("https://cdn.example.com/avatar.svg");

            RegisterResponse expectedResponse = new RegisterResponse(
                    userId,
                    email,
                    "Test User",
                    "https://cdn.example.com/avatar.svg",
                    UserRole.ROLE_CUSTOMER,
                    UserStatus.ACTIVE
            );
            when(userMapper.toResponse(any(User.class), eq("https://cdn.example.com/avatar.svg")))
                    .thenReturn(expectedResponse);

            // Act
            RegisterResponse actualResponse = authService.register(registerRequest);

            // Assert
            assertThat(actualResponse).isNotNull();
            assertThat(actualResponse.email()).isEqualTo(email);
            verify(userService).save(any(User.class));
            verify(cartService).createCart(any(User.class));
        }

        @Test
        @DisplayName("Should throw AUTH_EMAIL_ALREADY_EXISTS when email already registered")
        void register_WhenEmailExists_ShouldThrowAppException() {
            // Arrange
            when(userService.existsByEmail(email)).thenReturn(true);

            // Act & Assert
            assertThatThrownBy(() -> authService.register(registerRequest))
                    .isInstanceOf(AppException.class)
                    .satisfies(ex -> assertThat(((AppException) ex).getErrorCode())
                            .isEqualTo(ErrorCode.AUTH_EMAIL_ALREADY_EXISTS));

            verify(userService, never()).save(any());
            verify(cartService, never()).createCart(any());
        }
    }

    // ==========================================
    // Login Tests
    // ==========================================
    @Nested
    @DisplayName("login()")
    class LoginTests {

        private final LoginRequest loginRequest = new LoginRequest(email, rawPassword);

        @Test
        @DisplayName("Should successfully login and return tokens with user summary")
        void login_WhenCredentialsValid_ShouldReturnAuthResponse() {
            // Arrange
            CustomUserDetails userDetails = new CustomUserDetails(sampleUser);
            Authentication authentication = mock(Authentication.class);
            when(authentication.getPrincipal()).thenReturn(userDetails);
            when(authenticationManager.authenticate(any(UsernamePasswordAuthenticationToken.class)))
                    .thenReturn(authentication);

            when(jwtTokenProvider.generateToken(any(TokenClaims.class))).thenReturn("access-token-123");
            when(refreshTokenService.create(userId.toString())).thenReturn("refresh-token-123");
            when(objectStorageService.getPublicUrl(any())).thenReturn("https://cdn.example.com/avatar.svg");

            UserSummaryResponse userSummary = new UserSummaryResponse(
                    userId,
                    email,
                    "Test User",
                    "https://cdn.example.com/avatar.svg",
                    UserRole.ROLE_CUSTOMER
            );
            when(userMapper.toSummaryResponse(eq(sampleUser), eq("https://cdn.example.com/avatar.svg")))
                    .thenReturn(userSummary);

            // Act
            AuthResponse response = authService.login(loginRequest);

            // Assert
            assertThat(response).isNotNull();
            assertThat(response.token().accessToken()).isEqualTo("access-token-123");
            assertThat(response.token().refreshToken()).isEqualTo("refresh-token-123");
            assertThat(response.user().email()).isEqualTo(email);
        }

        @Test
        @DisplayName("Should throw BadCredentialsException when password does not match")
        void login_WhenInvalidCredentials_ShouldPropagateException() {
            // Arrange
            when(authenticationManager.authenticate(any(UsernamePasswordAuthenticationToken.class)))
                    .thenThrow(new BadCredentialsException("Bad credentials"));

            // Act & Assert
            assertThatThrownBy(() -> authService.login(loginRequest))
                    .isInstanceOf(BadCredentialsException.class);

            verify(jwtTokenProvider, never()).generateToken(any());
            verify(refreshTokenService, never()).create(any());
        }
    }

    // ==========================================
    // Refresh Token Tests
    // ==========================================
    @Nested
    @DisplayName("refresh()")
    class RefreshTokenTests {

        private final RefreshTokenRequest refreshRequest = new RefreshTokenRequest("current-refresh-token");

        @Test
        @DisplayName("Should rotate tokens successfully when refresh token is valid")
        void refresh_WhenTokenValid_ShouldReturnNewTokens() {
            // Arrange
            when(refreshTokenService.getPayload("current-refresh-token"))
                    .thenReturn(Optional.of(userId.toString()));
            when(userService.findById(userId)).thenReturn(Optional.of(sampleUser));
            when(jwtTokenProvider.generateToken(any(TokenClaims.class))).thenReturn("new-access-token");
            when(refreshTokenService.create(userId.toString())).thenReturn("new-refresh-token");

            // Act
            TokenResponse response = authService.refresh(refreshRequest);

            // Assert
            assertThat(response).isNotNull();
            assertThat(response.accessToken()).isEqualTo("new-access-token");
            assertThat(response.refreshToken()).isEqualTo("new-refresh-token");
            verify(refreshTokenService).revoke("current-refresh-token");
        }

        @Test
        @DisplayName("Should throw AUTH_REFRESH_TOKEN_INVALID when token not found in Redis")
        void refresh_WhenTokenNotFoundInRedis_ShouldThrowAppException() {
            // Arrange
            when(refreshTokenService.getPayload("current-refresh-token")).thenReturn(Optional.empty());

            // Act & Assert
            assertThatThrownBy(() -> authService.refresh(refreshRequest))
                    .isInstanceOf(AppException.class)
                    .satisfies(ex -> assertThat(((AppException) ex).getErrorCode())
                            .isEqualTo(ErrorCode.AUTH_REFRESH_TOKEN_INVALID));

            verify(refreshTokenService, never()).revoke(any());
            verify(jwtTokenProvider, never()).generateToken(any());
        }

        @Test
        @DisplayName("Should throw USER_NOT_FOUND when user not found in DB")
        void refresh_WhenUserNotFoundInDb_ShouldThrowAppException() {
            // Arrange
            when(refreshTokenService.getPayload("current-refresh-token"))
                    .thenReturn(Optional.of(userId.toString()));
            when(userService.findById(userId)).thenReturn(Optional.empty());

            // Act & Assert
            assertThatThrownBy(() -> authService.refresh(refreshRequest))
                    .isInstanceOf(AppException.class)
                    .satisfies(ex -> assertThat(((AppException) ex).getErrorCode())
                            .isEqualTo(ErrorCode.USER_NOT_FOUND));

            verify(refreshTokenService).revoke("current-refresh-token");
        }

        @Test
        @DisplayName("Should throw AUTH_USER_BANNED when user status is BANNED")
        void refresh_WhenUserIsBanned_ShouldThrowAppException() {
            // Arrange
            sampleUser.setStatus(UserStatus.BANNED);
            when(refreshTokenService.getPayload("current-refresh-token"))
                    .thenReturn(Optional.of(userId.toString()));
            when(userService.findById(userId)).thenReturn(Optional.of(sampleUser));

            // Act & Assert
            assertThatThrownBy(() -> authService.refresh(refreshRequest))
                    .isInstanceOf(AppException.class)
                    .satisfies(ex -> assertThat(((AppException) ex).getErrorCode())
                            .isEqualTo(ErrorCode.AUTH_USER_BANNED));

            verify(jwtTokenProvider, never()).generateToken(any());
        }

        @Test
        @DisplayName("Should throw AUTH_USER_INACTIVE when user status is INACTIVE")
        void refresh_WhenUserIsInactive_ShouldThrowAppException() {
            // Arrange
            sampleUser.setStatus(UserStatus.INACTIVE);
            when(refreshTokenService.getPayload("current-refresh-token"))
                    .thenReturn(Optional.of(userId.toString()));
            when(userService.findById(userId)).thenReturn(Optional.of(sampleUser));

            // Act & Assert
            assertThatThrownBy(() -> authService.refresh(refreshRequest))
                    .isInstanceOf(AppException.class)
                    .satisfies(ex -> assertThat(((AppException) ex).getErrorCode())
                            .isEqualTo(ErrorCode.AUTH_USER_INACTIVE));

            verify(jwtTokenProvider, never()).generateToken(any());
        }
    }

    // ==========================================
    // Logout Tests
    // ==========================================
    @Nested
    @DisplayName("logout()")
    class LogoutTests {

        private final RefreshTokenRequest logoutRequest = new RefreshTokenRequest("refresh-token-to-revoke");
        private final String accessToken = "access-token-to-blacklist";

        @Test
        @DisplayName("Should revoke refresh token and blacklist access token when remaining TTL is positive")
        void logout_WhenValidTokensProvided_ShouldRevokeAndBlacklist() {
            // Arrange
            Duration remainingTtl = Duration.ofMinutes(10);
            when(jwtTokenProvider.getRemainingTtl(accessToken)).thenReturn(remainingTtl);

            // Act
            authService.logout(logoutRequest, accessToken);

            // Assert
            verify(refreshTokenService).revoke("refresh-token-to-revoke");
            verify(tokenBlacklistService).add(accessToken, remainingTtl);
        }

        @Test
        @DisplayName("Should only revoke refresh token when access token is already expired or TTL <= 0")
        void logout_WhenAccessTokenIsExpired_ShouldOnlyRevokeRefreshToken() {
            // Arrange
            when(jwtTokenProvider.getRemainingTtl(accessToken)).thenReturn(Duration.ZERO);

            // Act
            authService.logout(logoutRequest, accessToken);

            // Assert
            verify(refreshTokenService).revoke("refresh-token-to-revoke");
            verify(tokenBlacklistService, never()).add(any(), any());
        }

        @Test
        @DisplayName("Should not crash or blacklist when access token is null or blank")
        void logout_WhenAccessTokenIsBlank_ShouldOnlyRevokeRefreshToken() {
            // Act
            authService.logout(logoutRequest, null);
            authService.logout(logoutRequest, "   ");

            // Assert
            verify(refreshTokenService, times(2)).revoke("refresh-token-to-revoke");
            verify(jwtTokenProvider, never()).getRemainingTtl(any());
            verify(tokenBlacklistService, never()).add(any(), any());
        }
    }
}
