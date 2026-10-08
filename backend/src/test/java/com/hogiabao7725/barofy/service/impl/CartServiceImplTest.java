package com.hogiabao7725.barofy.service.impl;

import com.hogiabao7725.barofy.entity.Cart;
import com.hogiabao7725.barofy.entity.User;
import com.hogiabao7725.barofy.repository.CartRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.verify;

@ExtendWith(MockitoExtension.class)
class CartServiceImplTest {

    @Mock
    private CartRepository cartRepository;

    @InjectMocks
    private CartServiceImpl cartService;

    @Nested
    @DisplayName("createCart()")
    class CreateCartTests {

        @Test
        @DisplayName("Should successfully create and save a new cart for user")
        void createCart_WhenValidUser_ShouldSaveCart() {
            // Arrange
            User user = User.builder()
                    .id(UUID.randomUUID())
                    .email("test@example.com")
                    .build();

            // Act
            cartService.createCart(user);

            // Assert
            ArgumentCaptor<Cart> cartCaptor = ArgumentCaptor.forClass(Cart.class);
            verify(cartRepository).save(cartCaptor.capture());

            Cart savedCart = cartCaptor.getValue();
            assertThat(savedCart).isNotNull();
            assertThat(savedCart.getUser()).isEqualTo(user);
        }
    }
}
