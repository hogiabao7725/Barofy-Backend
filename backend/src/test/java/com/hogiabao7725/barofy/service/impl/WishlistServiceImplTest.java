package com.hogiabao7725.barofy.service.impl;

import com.hogiabao7725.barofy.dto.wishlist.response.WishlistCheckResponse;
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

    @Nested
    @DisplayName("getWishlist()")
    class GetWishlistTests {

        @Test
        @DisplayName("Should return wishlist items correctly mapped with isAvailable flag")
        void getWishlist_WhenItemsExist_ShouldReturnListOfWishlistItemResponse() {
            // Arrange
            Category inactiveCategory = Category.builder()
                    .id(UUID.randomUUID())
                    .name("Books")
                    .active(false)
                    .build();

            Product inactiveCatProduct = Product.builder()
                    .id(UUID.randomUUID())
                    .name("Java in Action")
                    .category(inactiveCategory)
                    .price(new BigDecimal("500000"))
                    .stock(10)
                    .thumbnailKey("products/book.png")
                    .active(true)
                    .build();

            Instant now = Instant.now();
            UUID item1Id = UUID.randomUUID();
            UUID item2Id = UUID.randomUUID();

            WishlistItem item1 = WishlistItem.builder()
                    .user(sampleUser)
                    .product(sampleProduct)
                    .build();
            ReflectionTestUtils.setField(item1, "id", item1Id);
            ReflectionTestUtils.setField(item1, "createdAt", now);

            WishlistItem item2 = WishlistItem.builder()
                    .user(sampleUser)
                    .product(inactiveCatProduct)
                    .build();
            ReflectionTestUtils.setField(item2, "id", item2Id);
            ReflectionTestUtils.setField(item2, "createdAt", now.minusSeconds(60));

            when(wishlistItemRepository.findAllByUserIdOrderByCreatedAtDesc(userId))
                    .thenReturn(java.util.List.of(item1, item2));
            when(objectStorageService.getPublicUrl("products/headphones.png"))
                    .thenReturn("https://cdn.example.com/headphones.png");
            when(objectStorageService.getPublicUrl("products/book.png"))
                    .thenReturn("https://cdn.example.com/book.png");

            // Act
            java.util.List<WishlistItemResponse> result = wishlistService.getWishlist(userId);

            // Assert
            assertThat(result).hasSize(2);

            WishlistItemResponse first = result.get(0);
            assertThat(first.id()).isEqualTo(item1Id);
            assertThat(first.addedAt()).isEqualTo(now);
            assertThat(first.product().id()).isEqualTo(productId);
            assertThat(first.product().name()).isEqualTo("Wireless Headphones");
            assertThat(first.product().imageUrl()).isEqualTo("https://cdn.example.com/headphones.png");
            assertThat(first.product().isAvailable()).isTrue();

            WishlistItemResponse second = result.get(1);
            assertThat(second.id()).isEqualTo(item2Id);
            assertThat(second.product().id()).isEqualTo(inactiveCatProduct.getId());
            assertThat(second.product().isAvailable()).isFalse(); // Category is inactive

            verify(wishlistItemRepository).findAllByUserIdOrderByCreatedAtDesc(userId);
        }

        @Test
        @DisplayName("Should return empty list when user has no items in wishlist")
        void getWishlist_WhenEmpty_ShouldReturnEmptyList() {
            // Arrange
            when(wishlistItemRepository.findAllByUserIdOrderByCreatedAtDesc(userId))
                    .thenReturn(java.util.List.of());

            // Act
            java.util.List<WishlistItemResponse> result = wishlistService.getWishlist(userId);

            // Assert
            assertThat(result).isEmpty();
            verify(wishlistItemRepository).findAllByUserIdOrderByCreatedAtDesc(userId);
        }
    }

    @Nested
    @DisplayName("removeFromWishlist()")
    class RemoveFromWishlistTests {

        @Test
        @DisplayName("Should invoke deleteByUserIdAndProductId with userId and productId")
        void removeFromWishlist_ShouldCallRepositoryDelete() {
            // Act
            wishlistService.removeFromWishlist(userId, productId);

            // Assert
            verify(wishlistItemRepository).deleteByUserIdAndProductId(userId, productId);
        }
    }

    @Nested
    @DisplayName("checkWishlist()")
    class CheckWishlistTests {

        @Test
        @DisplayName("Should return inWishlist=true when product is in wishlist")
        void checkWishlist_WhenInWishlist_ShouldReturnTrue() {
            // Arrange
            when(wishlistItemRepository.existsByUserIdAndProductId(userId, productId)).thenReturn(true);

            // Act
            WishlistCheckResponse response = wishlistService.checkWishlist(userId, productId);

            // Assert
            assertThat(response).isNotNull();
            assertThat(response.productId()).isEqualTo(productId);
            assertThat(response.inWishlist()).isTrue();
            verify(wishlistItemRepository).existsByUserIdAndProductId(userId, productId);
        }

        @Test
        @DisplayName("Should return inWishlist=false when product is not in wishlist")
        void checkWishlist_WhenNotInWishlist_ShouldReturnFalse() {
            // Arrange
            when(wishlistItemRepository.existsByUserIdAndProductId(userId, productId)).thenReturn(false);

            // Act
            WishlistCheckResponse response = wishlistService.checkWishlist(userId, productId);

            // Assert
            assertThat(response).isNotNull();
            assertThat(response.productId()).isEqualTo(productId);
            assertThat(response.inWishlist()).isFalse();
            verify(wishlistItemRepository).existsByUserIdAndProductId(userId, productId);
        }
    }

    @Nested
    @DisplayName("clearWishlist()")
    class ClearWishlistTests {

        @Test
        @DisplayName("Should invoke deleteAllByUserId with userId")
        void clearWishlist_ShouldCallRepository() {
            // Act
            wishlistService.clearWishlist(userId);

            // Assert
            verify(wishlistItemRepository).deleteAllByUserId(userId);
        }
    }
}
