package com.hogiabao7725.barofy.service.impl;

import com.hogiabao7725.barofy.dto.wishlist.response.WishlistItemResponse;
import com.hogiabao7725.barofy.entity.Category;
import com.hogiabao7725.barofy.entity.Product;
import com.hogiabao7725.barofy.entity.User;
import com.hogiabao7725.barofy.entity.WishlistItem;
import com.hogiabao7725.barofy.exception.AppException;
import com.hogiabao7725.barofy.exception.ErrorCode;
import com.hogiabao7725.barofy.mapper.WishlistMapper;
import com.hogiabao7725.barofy.repository.WishlistItemRepository;
import com.hogiabao7725.barofy.service.ObjectStorageService;
import com.hogiabao7725.barofy.service.ProductService;
import com.hogiabao7725.barofy.service.UserService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Spy;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class WishlistServiceImplTest {

    @Mock
    private WishlistItemRepository wishlistItemRepository;

    @Mock
    private ProductService productService;

    @Mock
    private UserService userService;

    @Mock
    private ObjectStorageService objectStorageService;

    @Spy
    private WishlistMapper wishlistMapper = org.mapstruct.factory.Mappers.getMapper(WishlistMapper.class);

    @InjectMocks
    private WishlistServiceImpl wishlistService;

    private User sampleUser;
    private Product sampleProduct;
    private Category sampleCategory;

    private final UUID userId = UUID.randomUUID();
    private final UUID productId = UUID.randomUUID();

    @BeforeEach
    void setUp() {
        sampleUser = User.builder()
                .id(userId)
                .email("test@example.com")
                .build();

        sampleCategory = Category.builder()
                .id(UUID.randomUUID())
                .name("Electronics")
                .active(true)
                .build();

        sampleProduct = Product.builder()
                .id(productId)
                .name("Wireless Headphones")
                .category(sampleCategory)
                .price(new BigDecimal("2500000"))
                .stock(50)
                .thumbnailKey("products/headphones.png")
                .active(true)
                .build();
    }

    @Nested
    @DisplayName("addToWishlist()")
    class AddToWishlistTests {

        @Test
        @DisplayName("Should successfully add product to wishlist and return response")
        void addToWishlist_WhenValid_ShouldSaveAndReturnWishlistItemResponse() {
            // Arrange
            when(productService.getActiveEntityById(productId)).thenReturn(sampleProduct);
            when(wishlistItemRepository.existsByUserIdAndProductId(userId, productId)).thenReturn(false);
            when(userService.getReferenceById(userId)).thenReturn(sampleUser);

            UUID wishlistItemId = UUID.randomUUID();
            Instant now = Instant.now();

            when(wishlistItemRepository.save(any(WishlistItem.class))).thenAnswer(invocation -> {
                WishlistItem item = invocation.getArgument(0);
                ReflectionTestUtils.setField(item, "id", wishlistItemId);
                ReflectionTestUtils.setField(item, "createdAt", now);
                return item;
            });

            when(objectStorageService.getPublicUrl("products/headphones.png"))
                    .thenReturn("https://cdn.example.com/headphones.png");

            // Act
            WishlistItemResponse response = wishlistService.addToWishlist(userId, productId);

            // Assert
            assertThat(response).isNotNull();
            assertThat(response.id()).isEqualTo(wishlistItemId);
            assertThat(response.addedAt()).isEqualTo(now);
            assertThat(response.product()).isNotNull();
            assertThat(response.product().id()).isEqualTo(productId);
            assertThat(response.product().name()).isEqualTo("Wireless Headphones");
            assertThat(response.product().imageUrl()).isEqualTo("https://cdn.example.com/headphones.png");
            assertThat(response.product().price()).isEqualByComparingTo(new BigDecimal("2500000"));
            assertThat(response.product().stock()).isEqualTo(50);
            assertThat(response.product().isAvailable()).isTrue();

            ArgumentCaptor<WishlistItem> captor = ArgumentCaptor.forClass(WishlistItem.class);
            verify(wishlistItemRepository).save(captor.capture());
            WishlistItem saved = captor.getValue();
            assertThat(saved.getUser()).isEqualTo(sampleUser);
            assertThat(saved.getProduct()).isEqualTo(sampleProduct);
        }

        @Test
        @DisplayName("Should throw PRODUCT_NOT_FOUND when product is inactive or not found")
        void addToWishlist_WhenProductNotFound_ShouldThrowAppException() {
            // Arrange
            when(productService.getActiveEntityById(productId))
                    .thenThrow(new AppException(ErrorCode.PRODUCT_NOT_FOUND));

            // Act & Assert
            assertThatThrownBy(() -> wishlistService.addToWishlist(userId, productId))
                    .isInstanceOf(AppException.class)
                    .satisfies(ex -> assertThat(((AppException) ex).getErrorCode())
                            .isEqualTo(ErrorCode.PRODUCT_NOT_FOUND));

            verify(wishlistItemRepository, never()).save(any());
        }

        @Test
        @DisplayName("Should throw PRODUCT_ALREADY_IN_WISHLIST when product is already in wishlist")
        void addToWishlist_WhenAlreadyInWishlist_ShouldThrowAppException() {
            // Arrange
            when(productService.getActiveEntityById(productId)).thenReturn(sampleProduct);
            when(wishlistItemRepository.existsByUserIdAndProductId(userId, productId)).thenReturn(true);

            // Act & Assert
            assertThatThrownBy(() -> wishlistService.addToWishlist(userId, productId))
                    .isInstanceOf(AppException.class)
                    .satisfies(ex -> assertThat(((AppException) ex).getErrorCode())
                            .isEqualTo(ErrorCode.PRODUCT_ALREADY_IN_WISHLIST));

            verify(wishlistItemRepository, never()).save(any());
        }
    }
}
