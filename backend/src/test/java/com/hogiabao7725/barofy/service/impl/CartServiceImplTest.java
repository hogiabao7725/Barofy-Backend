package com.hogiabao7725.barofy.service.impl;

import com.hogiabao7725.barofy.entity.Cart;
import com.hogiabao7725.barofy.entity.User;
import com.hogiabao7725.barofy.repository.CartRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CartServiceImplTest {

    @Mock
    private CartRepository cartRepository;

    private CartServiceImpl cartService;

    @BeforeEach
    void setUp() {
        cartService = new CartServiceImpl(cartRepository);
    }

    @Test
    void createCartForUser_shouldCreateNewCart_whenCartDoesNotExist() {
        // Arrange
        UUID userId = UUID.randomUUID();
        User user = User.builder().id(userId).clerkId("clerk_123").build();

        when(cartRepository.existsByUserId(userId)).thenReturn(false);

        // Act
        cartService.createCartForUser(user);

        // Assert
        verify(cartRepository).existsByUserId(userId);
        ArgumentCaptor<Cart> cartCaptor = ArgumentCaptor.forClass(Cart.class);
        verify(cartRepository).save(cartCaptor.capture());
        assertThat(cartCaptor.getValue().getUser()).isEqualTo(user);
    }

    @Test
    void createCartForUser_shouldDoNothing_whenCartAlreadyExists() {
        // Arrange
        UUID userId = UUID.randomUUID();
        User user = User.builder().id(userId).clerkId("clerk_123").build();

        when(cartRepository.existsByUserId(userId)).thenReturn(true);

        // Act
        cartService.createCartForUser(user);

        // Assert
        verify(cartRepository).existsByUserId(userId);
        verify(cartRepository, never()).save(any());
    }
}
