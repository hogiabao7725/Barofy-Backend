package com.hogiabao7725.barofy.service.impl;

import com.hogiabao7725.barofy.dto.cart.request.AddToCartRequest;
import com.hogiabao7725.barofy.dto.cart.request.GetSelectedCartItemsRequest;
import com.hogiabao7725.barofy.dto.cart.request.RemoveCartItemsRequest;
import com.hogiabao7725.barofy.dto.cart.request.UpdateCartItemRequest;
import com.hogiabao7725.barofy.dto.cart.response.CartResponse;
import com.hogiabao7725.barofy.entity.Cart;
import com.hogiabao7725.barofy.entity.CartItem;
import com.hogiabao7725.barofy.entity.Category;
import com.hogiabao7725.barofy.entity.Product;
import com.hogiabao7725.barofy.entity.User;
import com.hogiabao7725.barofy.exception.AppException;
import com.hogiabao7725.barofy.exception.ErrorCode;
import com.hogiabao7725.barofy.repository.CartItemRepository;
import com.hogiabao7725.barofy.repository.CartRepository;
import com.hogiabao7725.barofy.service.ProductService;
import com.hogiabao7725.barofy.mapper.CartMapper;
import com.hogiabao7725.barofy.service.ObjectStorageService;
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

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CartServiceImplTest {

    @Mock
    private CartRepository cartRepository;

    @Mock
    private CartItemRepository cartItemRepository;

    @Mock
    private ProductService productService;

    @Mock
    private ObjectStorageService objectStorageService;

    @Spy
    private CartMapper cartMapper = org.mapstruct.factory.Mappers.getMapper(CartMapper.class);

    @InjectMocks
    private CartServiceImpl cartService;

    private User sampleUser;
    private Cart sampleCart;
    private Product sampleProduct;
    private Category sampleCategory;

    private final UUID userId = UUID.randomUUID();
    private final UUID cartId = UUID.randomUUID();
    private final UUID productId = UUID.randomUUID();

    @BeforeEach
    void setUp() {
        sampleUser = User.builder()
                .id(userId)
                .email("test@example.com")
                .build();

        sampleCart = Cart.builder()
                .id(cartId)
                .user(sampleUser)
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
    @DisplayName("addItemToCart()")
    class AddItemToCartTests {

        @Test
        @DisplayName("Should successfully add a new item to cart")
        void addItemToCart_WhenNewItem_ShouldCreateCartItemAndReturnCartResponse() {
            // Arrange
            AddToCartRequest request = new AddToCartRequest(productId, 2);

            when(cartRepository.findByUserId(userId)).thenReturn(Optional.of(sampleCart));
            when(productService.getActiveEntityById(productId)).thenReturn(sampleProduct);
            when(cartItemRepository.findByCartIdAndProductId(cartId, productId))
                    .thenReturn(Optional.empty());

            CartItem createdItem = CartItem.builder()
                    .id(UUID.randomUUID())
                    .cart(sampleCart)
                    .product(sampleProduct)
                    .quantity(2)
                    .build();

            when(cartItemRepository.findAllByCartIdWithProduct(cartId))
                    .thenReturn(List.of(createdItem));
            when(objectStorageService.getPublicUrl("products/headphones.png"))
                    .thenReturn("https://cdn.example.com/headphones.png");

            // Act
            CartResponse response = cartService.addItemToCart(userId, request);

            // Assert
            assertThat(response).isNotNull();
            assertThat(response.id()).isEqualTo(cartId);
            assertThat(response.totalQuantity()).isEqualTo(2);
            assertThat(response.totalPrice()).isEqualByComparingTo(new BigDecimal("5000000"));
            assertThat(response.items()).hasSize(1);
            assertThat(response.items().getFirst().product().name()).isEqualTo("Wireless Headphones");
            assertThat(response.items().getFirst().isAvailable()).isTrue();

            verify(cartItemRepository).save(any(CartItem.class));
        }

        @Test
        @DisplayName("Should accumulate quantity when item already exists in cart")
        void addItemToCart_WhenItemAlreadyExists_ShouldAccumulateQuantity() {
            // Arrange
            AddToCartRequest request = new AddToCartRequest(productId, 3);

            when(cartRepository.findByUserId(userId)).thenReturn(Optional.of(sampleCart));
            when(productService.getActiveEntityById(productId)).thenReturn(sampleProduct);

            CartItem existingItem = CartItem.builder()
                    .id(UUID.randomUUID())
                    .cart(sampleCart)
                    .product(sampleProduct)
                    .quantity(2)
                    .build();

            when(cartItemRepository.findByCartIdAndProductId(cartId, productId))
                    .thenReturn(Optional.of(existingItem));

            when(cartItemRepository.findAllByCartIdWithProduct(cartId))
                    .thenReturn(List.of(existingItem));
            when(objectStorageService.getPublicUrl(any())).thenReturn("https://cdn.example.com/img.png");

            // Act
            CartResponse response = cartService.addItemToCart(userId, request);

            // Assert
            assertThat(response).isNotNull();
            assertThat(existingItem.getQuantity()).isEqualTo(5);
            verify(cartItemRepository, never()).save(any(CartItem.class));
        }

        @Test
        @DisplayName("Should throw CART_NOT_FOUND when cart does not exist for user")
        void addItemToCart_WhenCartDoesNotExist_ShouldThrowAppException() {
            // Arrange
            AddToCartRequest request = new AddToCartRequest(productId, 1);

            when(cartRepository.findByUserId(userId)).thenReturn(Optional.empty());

            // Act & Assert
            assertThatThrownBy(() -> cartService.addItemToCart(userId, request))
                    .isInstanceOf(AppException.class)
                    .satisfies(ex -> assertThat(((AppException) ex).getErrorCode())
                            .isEqualTo(ErrorCode.CART_NOT_FOUND));

            verify(cartItemRepository, never()).save(any());
        }

        @Test
        @DisplayName("Should throw PRODUCT_NOT_FOUND when product is inactive or not found")
        void addItemToCart_WhenProductNotFound_ShouldThrowAppException() {
            // Arrange
            AddToCartRequest request = new AddToCartRequest(productId, 1);

            when(cartRepository.findByUserId(userId)).thenReturn(Optional.of(sampleCart));
            when(productService.getActiveEntityById(productId))
                    .thenThrow(new AppException(ErrorCode.PRODUCT_NOT_FOUND));

            // Act & Assert
            assertThatThrownBy(() -> cartService.addItemToCart(userId, request))
                    .isInstanceOf(AppException.class)
                    .satisfies(ex -> assertThat(((AppException) ex).getErrorCode())
                            .isEqualTo(ErrorCode.PRODUCT_NOT_FOUND));

            verify(cartItemRepository, never()).save(any());
        }

        @Test
        @DisplayName("Should throw CART_ITEM_MAX_QUANTITY_EXCEEDED when quantity exceeds 99")
        void addItemToCart_WhenQuantityExceeds99_ShouldThrowAppException() {
            // Arrange
            AddToCartRequest request = new AddToCartRequest(productId, 10);

            when(cartRepository.findByUserId(userId)).thenReturn(Optional.of(sampleCart));
            when(productService.getActiveEntityById(productId)).thenReturn(sampleProduct);

            CartItem existingItem = CartItem.builder()
                    .id(UUID.randomUUID())
                    .cart(sampleCart)
                    .product(sampleProduct)
                    .quantity(95)
                    .build();

            when(cartItemRepository.findByCartIdAndProductId(cartId, productId))
                    .thenReturn(Optional.of(existingItem));

            // Act & Assert
            assertThatThrownBy(() -> cartService.addItemToCart(userId, request))
                    .isInstanceOf(AppException.class)
                    .satisfies(ex -> assertThat(((AppException) ex).getErrorCode())
                            .isEqualTo(ErrorCode.CART_ITEM_MAX_QUANTITY_EXCEEDED));

            verify(cartItemRepository, never()).save(any());
        }

        @Test
        @DisplayName("Should throw INSUFFICIENT_STOCK when quantity exceeds product stock")
        void addItemToCart_WhenStockInsufficient_ShouldThrowAppException() {
            // Arrange
            sampleProduct.setStock(5);
            AddToCartRequest request = new AddToCartRequest(productId, 6);

            when(cartRepository.findByUserId(userId)).thenReturn(Optional.of(sampleCart));
            when(productService.getActiveEntityById(productId)).thenReturn(sampleProduct);
            when(cartItemRepository.findByCartIdAndProductId(cartId, productId))
                    .thenReturn(Optional.empty());

            // Act & Assert
            assertThatThrownBy(() -> cartService.addItemToCart(userId, request))
                    .isInstanceOf(AppException.class)
                    .satisfies(ex -> assertThat(((AppException) ex).getErrorCode())
                            .isEqualTo(ErrorCode.INSUFFICIENT_STOCK));

            verify(cartItemRepository, never()).save(any());
        }
    }

    @Nested
    @DisplayName("getCart()")
    class GetCartTests {

        @Test
        @DisplayName("Should return cart response with calculated totals excluding unavailable items")
        void getCart_WhenCartExists_ShouldReturnCartResponse() {
            // Arrange
            CartItem availableItem = CartItem.builder()
                    .id(UUID.randomUUID())
                    .cart(sampleCart)
                    .product(sampleProduct)
                    .quantity(2)
                    .build();

            Product outOfStockProduct = Product.builder()
                    .id(UUID.randomUUID())
                    .name("Out of Stock Item")
                    .category(sampleCategory)
                    .price(new BigDecimal("1000000"))
                    .stock(0)
                    .thumbnailKey("products/oos.png")
                    .active(true)
                    .build();

            CartItem unavailableItem = CartItem.builder()
                    .id(UUID.randomUUID())
                    .cart(sampleCart)
                    .product(outOfStockProduct)
                    .quantity(1)
                    .build();

            when(cartRepository.findByUserId(userId)).thenReturn(Optional.of(sampleCart));
            when(cartItemRepository.findAllByCartIdWithProduct(cartId))
                    .thenReturn(List.of(availableItem, unavailableItem));
            when(objectStorageService.getPublicUrl(any())).thenReturn("https://cdn.example.com/img.png");

            // Act
            CartResponse response = cartService.getCart(userId);

            // Assert
            assertThat(response).isNotNull();
            assertThat(response.id()).isEqualTo(cartId);
            assertThat(response.items()).hasSize(2);

            assertThat(response.items().get(0).isAvailable()).isTrue();
            assertThat(response.items().get(1).isAvailable()).isFalse();

            assertThat(response.totalQuantity()).isEqualTo(2);
            assertThat(response.totalPrice()).isEqualByComparingTo(new BigDecimal("5000000"));
        }

        @Test
        @DisplayName("Should throw CART_NOT_FOUND when cart does not exist for user")
        void getCart_WhenCartDoesNotExist_ShouldThrowAppException() {
            // Arrange
            when(cartRepository.findByUserId(userId)).thenReturn(Optional.empty());

            // Act & Assert
            assertThatThrownBy(() -> cartService.getCart(userId))
                    .isInstanceOf(AppException.class)
                    .satisfies(ex -> assertThat(((AppException) ex).getErrorCode())
                            .isEqualTo(ErrorCode.CART_NOT_FOUND));
        }
    }

    @Nested
    @DisplayName("updateCartItemQuantity()")
    class UpdateCartItemQuantityTests {

        @Test
        @DisplayName("Should successfully update item quantity and return cart response")
        void updateCartItemQuantity_WhenValid_ShouldUpdateQuantityAndReturnCartResponse() {
            // Arrange
            UpdateCartItemRequest request = new UpdateCartItemRequest(5);

            CartItem existingItem = CartItem.builder()
                    .id(UUID.randomUUID())
                    .cart(sampleCart)
                    .product(sampleProduct)
                    .quantity(2)
                    .build();

            when(cartRepository.findByUserId(userId)).thenReturn(Optional.of(sampleCart));
            when(cartItemRepository.findWithProductByCartIdAndProductId(cartId, productId))
                    .thenReturn(Optional.of(existingItem));
            when(cartItemRepository.findAllByCartIdWithProduct(cartId))
                    .thenReturn(List.of(existingItem));
            when(objectStorageService.getPublicUrl(any())).thenReturn("https://cdn.example.com/img.png");

            // Act
            CartResponse response = cartService.updateCartItemQuantity(userId, productId, request);

            // Assert
            assertThat(response).isNotNull();
            assertThat(existingItem.getQuantity()).isEqualTo(5);
            assertThat(response.totalQuantity()).isEqualTo(5);
            assertThat(response.totalPrice()).isEqualByComparingTo(new BigDecimal("12500000"));

            verify(cartItemRepository, never()).save(any(CartItem.class));
        }

        @Test
        @DisplayName("Should throw CART_NOT_FOUND when cart does not exist for user")
        void updateCartItemQuantity_WhenCartNotFound_ShouldThrowAppException() {
            // Arrange
            UpdateCartItemRequest request = new UpdateCartItemRequest(3);
            when(cartRepository.findByUserId(userId)).thenReturn(Optional.empty());

            // Act & Assert
            assertThatThrownBy(() -> cartService.updateCartItemQuantity(userId, productId, request))
                    .isInstanceOf(AppException.class)
                    .satisfies(ex -> assertThat(((AppException) ex).getErrorCode())
                            .isEqualTo(ErrorCode.CART_NOT_FOUND));

            verify(cartItemRepository, never()).save(any());
        }

        @Test
        @DisplayName("Should throw CART_ITEM_NOT_FOUND when item is not in cart")
        void updateCartItemQuantity_WhenItemNotFound_ShouldThrowAppException() {
            // Arrange
            UpdateCartItemRequest request = new UpdateCartItemRequest(3);
            when(cartRepository.findByUserId(userId)).thenReturn(Optional.of(sampleCart));
            when(cartItemRepository.findWithProductByCartIdAndProductId(cartId, productId))
                    .thenReturn(Optional.empty());

            // Act & Assert
            assertThatThrownBy(() -> cartService.updateCartItemQuantity(userId, productId, request))
                    .isInstanceOf(AppException.class)
                    .satisfies(ex -> assertThat(((AppException) ex).getErrorCode())
                            .isEqualTo(ErrorCode.CART_ITEM_NOT_FOUND));

            verify(cartItemRepository, never()).save(any());
        }

        @Test
        @DisplayName("Should throw CART_ITEM_MAX_QUANTITY_EXCEEDED when quantity exceeds 99")
        void updateCartItemQuantity_WhenQuantityExceeds99_ShouldThrowAppException() {
            // Arrange
            UpdateCartItemRequest request = new UpdateCartItemRequest(100);

            CartItem existingItem = CartItem.builder()
                    .id(UUID.randomUUID())
                    .cart(sampleCart)
                    .product(sampleProduct)
                    .quantity(2)
                    .build();

            when(cartRepository.findByUserId(userId)).thenReturn(Optional.of(sampleCart));
            when(cartItemRepository.findWithProductByCartIdAndProductId(cartId, productId))
                    .thenReturn(Optional.of(existingItem));

            // Act & Assert
            assertThatThrownBy(() -> cartService.updateCartItemQuantity(userId, productId, request))
                    .isInstanceOf(AppException.class)
                    .satisfies(ex -> assertThat(((AppException) ex).getErrorCode())
                            .isEqualTo(ErrorCode.CART_ITEM_MAX_QUANTITY_EXCEEDED));

            verify(cartItemRepository, never()).save(any());
        }

        @Test
        @DisplayName("Should throw INSUFFICIENT_STOCK when quantity exceeds product stock")
        void updateCartItemQuantity_WhenStockInsufficient_ShouldThrowAppException() {
            // Arrange
            sampleProduct.setStock(3);
            UpdateCartItemRequest request = new UpdateCartItemRequest(4);

            CartItem existingItem = CartItem.builder()
                    .id(UUID.randomUUID())
                    .cart(sampleCart)
                    .product(sampleProduct)
                    .quantity(2)
                    .build();

            when(cartRepository.findByUserId(userId)).thenReturn(Optional.of(sampleCart));
            when(cartItemRepository.findWithProductByCartIdAndProductId(cartId, productId))
                    .thenReturn(Optional.of(existingItem));

            // Act & Assert
            assertThatThrownBy(() -> cartService.updateCartItemQuantity(userId, productId, request))
                    .isInstanceOf(AppException.class)
                    .satisfies(ex -> assertThat(((AppException) ex).getErrorCode())
                            .isEqualTo(ErrorCode.INSUFFICIENT_STOCK));

            verify(cartItemRepository, never()).save(any());
        }
    }

    @Nested
    @DisplayName("removeItemFromCart()")
    class RemoveItemFromCartTests {

        @Test
        @DisplayName("Should successfully remove item and return updated cart response")
        void removeItemFromCart_WhenValid_ShouldDeleteItemAndReturnCartResponse() {
            // Arrange
            CartItem existingItem = CartItem.builder()
                    .id(UUID.randomUUID())
                    .cart(sampleCart)
                    .product(sampleProduct)
                    .quantity(2)
                    .build();

            when(cartRepository.findByUserId(userId)).thenReturn(Optional.of(sampleCart));
            when(cartItemRepository.findByCartIdAndProductId(cartId, productId))
                    .thenReturn(Optional.of(existingItem));
            when(cartItemRepository.findAllByCartIdWithProduct(cartId))
                    .thenReturn(List.of());

            // Act
            CartResponse response = cartService.removeItemFromCart(userId, productId);

            // Assert
            assertThat(response).isNotNull();
            assertThat(response.id()).isEqualTo(cartId);
            assertThat(response.totalQuantity()).isZero();
            assertThat(response.totalPrice()).isEqualByComparingTo(BigDecimal.ZERO);
            assertThat(response.items()).isEmpty();

            verify(cartItemRepository).delete(existingItem);
        }

        @Test
        @DisplayName("Should throw CART_NOT_FOUND when cart does not exist for user")
        void removeItemFromCart_WhenCartNotFound_ShouldThrowAppException() {
            // Arrange
            when(cartRepository.findByUserId(userId)).thenReturn(Optional.empty());

            // Act & Assert
            assertThatThrownBy(() -> cartService.removeItemFromCart(userId, productId))
                    .isInstanceOf(AppException.class)
                    .satisfies(ex -> assertThat(((AppException) ex).getErrorCode())
                            .isEqualTo(ErrorCode.CART_NOT_FOUND));

            verify(cartItemRepository, never()).delete(any());
        }

        @Test
        @DisplayName("Should throw CART_ITEM_NOT_FOUND when item is not in cart")
        void removeItemFromCart_WhenItemNotFound_ShouldThrowAppException() {
            // Arrange
            when(cartRepository.findByUserId(userId)).thenReturn(Optional.of(sampleCart));
            when(cartItemRepository.findByCartIdAndProductId(cartId, productId))
                    .thenReturn(Optional.empty());

            // Act & Assert
            assertThatThrownBy(() -> cartService.removeItemFromCart(userId, productId))
                    .isInstanceOf(AppException.class)
                    .satisfies(ex -> assertThat(((AppException) ex).getErrorCode())
                            .isEqualTo(ErrorCode.CART_ITEM_NOT_FOUND));

            verify(cartItemRepository, never()).delete(any());
        }
    }

    @Nested
    @DisplayName("removeItemsFromCart()")
    class RemoveItemsFromCartTests {

        @Test
        @DisplayName("Should successfully remove multiple items and return updated cart response")
        void removeItemsFromCart_WhenValid_ShouldDeleteItemsAndReturnCartResponse() {
            // Arrange
            List<UUID> productIds = List.of(productId, UUID.randomUUID());
            RemoveCartItemsRequest request = new RemoveCartItemsRequest(productIds);

            when(cartRepository.findByUserId(userId)).thenReturn(Optional.of(sampleCart));
            when(cartItemRepository.findAllByCartIdWithProduct(cartId)).thenReturn(List.of());

            // Act
            CartResponse response = cartService.removeItemsFromCart(userId, request);

            // Assert
            assertThat(response).isNotNull();
            assertThat(response.id()).isEqualTo(cartId);
            assertThat(response.totalQuantity()).isZero();
            assertThat(response.totalPrice()).isEqualByComparingTo(BigDecimal.ZERO);
            assertThat(response.items()).isEmpty();

            verify(cartItemRepository).deleteAllByCartIdAndProductIdIn(cartId, productIds);
        }

        @Test
        @DisplayName("Should throw CART_NOT_FOUND when cart does not exist for user")
        void removeItemsFromCart_WhenCartNotFound_ShouldThrowAppException() {
            // Arrange
            RemoveCartItemsRequest request = new RemoveCartItemsRequest(List.of(productId));
            when(cartRepository.findByUserId(userId)).thenReturn(Optional.empty());

            // Act & Assert
            assertThatThrownBy(() -> cartService.removeItemsFromCart(userId, request))
                    .isInstanceOf(AppException.class)
                    .satisfies(ex -> assertThat(((AppException) ex).getErrorCode())
                            .isEqualTo(ErrorCode.CART_NOT_FOUND));

            verify(cartItemRepository, never()).deleteAllByCartIdAndProductIdIn(any(), any());
        }
    }

    @Nested
    @DisplayName("clearCart()")
    class ClearCartTests {

        @Test
        @DisplayName("Should successfully delete all items and return empty cart response")
        void clearCart_WhenValidCart_ShouldDeleteAllItemsAndReturnEmptyCartResponse() {
            // Arrange
            when(cartRepository.findByUserId(userId)).thenReturn(Optional.of(sampleCart));

            // Act
            CartResponse response = cartService.clearCart(userId);

            // Assert
            assertThat(response).isNotNull();
            assertThat(response.id()).isEqualTo(cartId);
            assertThat(response.totalQuantity()).isZero();
            assertThat(response.totalPrice()).isEqualByComparingTo(BigDecimal.ZERO);
            assertThat(response.items()).isEmpty();

            verify(cartItemRepository).deleteAllByCartId(cartId);
        }

        @Test
        @DisplayName("Should throw CART_NOT_FOUND when cart does not exist for user")
        void clearCart_WhenCartNotFound_ShouldThrowAppException() {
            // Arrange
            when(cartRepository.findByUserId(userId)).thenReturn(Optional.empty());

            // Act & Assert
            assertThatThrownBy(() -> cartService.clearCart(userId))
                    .isInstanceOf(AppException.class)
                    .satisfies(ex -> assertThat(((AppException) ex).getErrorCode())
                            .isEqualTo(ErrorCode.CART_NOT_FOUND));

            verify(cartItemRepository, never()).deleteAllByCartId(any());
        }
    }

    @Nested
    @DisplayName("getCartItemsForCheckout")
    class GetCartItemsForCheckoutTests {

        @Test
        @DisplayName("Should return selected cart items successfully")
        void getCartItemsForCheckout_WhenValid_ShouldReturnSelectedItems() {
            // Arrange
            Cart cart = Cart.builder().id(cartId).user(sampleUser).build();
            UUID item1Id = UUID.randomUUID();
            CartItem item1 = CartItem.builder().id(item1Id).cart(cart).product(sampleProduct).quantity(1).build();

            when(cartItemRepository.findAllSelectedForCheckout(userId, Set.of(item1Id)))
                    .thenReturn(List.of(item1));

            // Act
            List<CartItem> result = cartService.getCartItemsForCheckout(userId, List.of(item1Id));

            // Assert
            assertThat(result).hasSize(1);
            assertThat(result.get(0).getId()).isEqualTo(item1Id);
        }

        @Test
        @DisplayName("Should throw CART_EMPTY when cartItemIds is null or empty")
        void getCartItemsForCheckout_WhenCartItemIdsEmpty_ShouldThrowAppException() {
            // Act & Assert
            assertThatThrownBy(() -> cartService.getCartItemsForCheckout(userId, List.of()))
                    .isInstanceOf(AppException.class)
                    .satisfies(ex -> assertThat(((AppException) ex).getErrorCode()).isEqualTo(ErrorCode.CART_EMPTY));
        }

        @Test
        @DisplayName("Should throw CART_ITEM_NOT_FOUND when requested item is not found or size mismatch")
        void getCartItemsForCheckout_WhenItemNotInCart_ShouldThrowAppException() {
            // Arrange
            UUID existingId = UUID.randomUUID();
            UUID missingId = UUID.randomUUID();
            Cart cart = Cart.builder().id(cartId).user(sampleUser).build();
            CartItem item1 = CartItem.builder().id(existingId).cart(cart).product(sampleProduct).quantity(1).build();

            when(cartItemRepository.findAllSelectedForCheckout(userId, Set.of(existingId, missingId)))
                    .thenReturn(List.of(item1));

            // Act & Assert
            assertThatThrownBy(() -> cartService.getCartItemsForCheckout(userId, List.of(existingId, missingId)))
                    .isInstanceOf(AppException.class)
                    .satisfies(ex -> assertThat(((AppException) ex).getErrorCode()).isEqualTo(ErrorCode.CART_ITEM_NOT_FOUND));
        }
    }

    @Nested
    @DisplayName("getSelectedCartItems")
    class GetSelectedCartItemsTests {

        @Test
        @DisplayName("Should return CartResponse containing only selected items")
        void getSelectedCartItems_WhenValid_ShouldReturnCartResponse() {
            // Arrange
            Cart cart = Cart.builder().id(cartId).user(sampleUser).build();
            UUID item1Id = UUID.randomUUID();
            CartItem item1 = CartItem.builder().id(item1Id).cart(cart).product(sampleProduct).quantity(2).build();

            when(cartItemRepository.findAllSelectedForCheckout(userId, Set.of(item1Id)))
                    .thenReturn(List.of(item1));
            when(objectStorageService.getPublicUrl("products/headphones.png"))
                    .thenReturn("https://cdn.example.com/headphones.png");

            GetSelectedCartItemsRequest request = new GetSelectedCartItemsRequest(List.of(item1Id));

            // Act
            CartResponse response = cartService.getSelectedCartItems(userId, request);

            // Assert
            assertThat(response).isNotNull();
            assertThat(response.id()).isEqualTo(cartId);
            assertThat(response.totalQuantity()).isEqualTo(2);
            assertThat(response.totalPrice()).isEqualByComparingTo(new BigDecimal("5000000"));
            assertThat(response.items()).hasSize(1);
            assertThat(response.items().getFirst().id()).isEqualTo(item1Id);
        }
    }
}
