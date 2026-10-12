package com.hogiabao7725.barofy.service.impl;

import com.hogiabao7725.barofy.dto.address.response.AddressResponse;
import com.hogiabao7725.barofy.dto.order.request.CreateOrderRequest;
import com.hogiabao7725.barofy.dto.order.request.UpdateOrderStatusRequest;
import com.hogiabao7725.barofy.dto.order.response.AdminOrderDetailResponse;
import com.hogiabao7725.barofy.dto.order.response.AdminOrderSummaryResponse;
import com.hogiabao7725.barofy.dto.order.response.OrderDetailResponse;
import com.hogiabao7725.barofy.dto.order.response.OrderSummaryResponse;
import com.hogiabao7725.barofy.entity.CartItem;
import com.hogiabao7725.barofy.entity.Category;
import com.hogiabao7725.barofy.entity.Order;
import com.hogiabao7725.barofy.entity.OrderItem;
import com.hogiabao7725.barofy.entity.Product;
import com.hogiabao7725.barofy.entity.User;
import com.hogiabao7725.barofy.enums.OrderStatus;
import com.hogiabao7725.barofy.enums.PaymentMethod;
import com.hogiabao7725.barofy.enums.PaymentStatus;
import com.hogiabao7725.barofy.exception.AppException;
import com.hogiabao7725.barofy.exception.ErrorCode;
import com.hogiabao7725.barofy.mapper.OrderMapper;
import com.hogiabao7725.barofy.repository.OrderItemRepository;
import com.hogiabao7725.barofy.repository.OrderRepository;
import com.hogiabao7725.barofy.service.AddressService;
import com.hogiabao7725.barofy.service.CartService;
import com.hogiabao7725.barofy.service.ObjectStorageService;
import com.hogiabao7725.barofy.service.ProductService;
import com.hogiabao7725.barofy.service.UserService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mapstruct.factory.Mappers;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Spy;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class OrderServiceImplTest {

    @Mock
    private OrderRepository orderRepository;

    @Mock
    private OrderItemRepository orderItemRepository;

    @Mock
    private AddressService addressService;

    @Mock
    private CartService cartService;

    @Mock
    private ProductService productService;

    @Mock
    private UserService userService;

    @Mock
    private ObjectStorageService objectStorageService;

    @Spy
    private OrderMapper orderMapper = Mappers.getMapper(OrderMapper.class);

    @InjectMocks
    private OrderServiceImpl orderService;

    private UUID userId;
    private UUID addressId;
    private UUID cartItemId;
    private UUID productId;
    private String rawAddressId;
    private List<String> rawCartItemIds;
    private User sampleUser;
    private AddressResponse sampleAddress;
    private Product sampleProduct;
    private Category sampleCategory;
    private CartItem sampleCartItem;

    @BeforeEach
    void setUp() {
        userId = UUID.randomUUID();
        addressId = UUID.randomUUID();
        cartItemId = UUID.randomUUID();
        productId = UUID.randomUUID();
        rawAddressId = addressId.toString();
        rawCartItemIds = List.of(cartItemId.toString());

        sampleUser = User.builder()
                .id(userId)
                .email("customer@example.com")
                .name("Hồ Gia Bảo")
                .build();

        sampleAddress = new AddressResponse(
                addressId,
                "Home",
                "Hồ Gia Bảo",
                "+84901234567",
                "123 Nguyễn Huệ",
                "Phường Bến Nghé",
                "Quận 1",
                "TP.HCM",
                "70000",
                true,
                Instant.now(),
                Instant.now()
        );

        sampleCategory = Category.builder()
                .id(UUID.randomUUID())
                .name("Electronics")
                .active(true)
                .build();

        sampleProduct = Product.builder()
                .id(productId)
                .name("Wireless Bluetooth Headphones")
                .price(new BigDecimal("2500000"))
                .stock(10)
                .thumbnailKey("products/headphones.jpg")
                .active(true)
                .category(sampleCategory)
                .build();

        sampleCartItem = CartItem.builder()
                .id(cartItemId)
                .product(sampleProduct)
                .quantity(2)
                .build();
    }

    @Nested
    @DisplayName("Create Order Tests")
    class CreateOrder {

        @Test
        @DisplayName("Should create order successfully with correct calculations and snapshots")
        void shouldCreateOrderSuccessfully() {
            // Arrange
            List<UUID> cartItemUuids = List.of(cartItemId);
            CreateOrderRequest request = new CreateOrderRequest(rawAddressId, PaymentMethod.STRIPE, rawCartItemIds);

            when(cartService.getCartItemsForCheckout(userId, cartItemUuids)).thenReturn(List.of(sampleCartItem));
            when(addressService.getAddressById(userId, addressId)).thenReturn(sampleAddress);
            when(userService.getReferenceById(userId)).thenReturn(sampleUser);
            when(objectStorageService.getPublicUrl("products/headphones.jpg"))
                    .thenReturn("https://cdn.example.com/products/headphones.jpg");

            when(orderRepository.save(any(Order.class))).thenAnswer(invocation -> {
                Order order = invocation.getArgument(0);
                assertThat(order.getId()).isNull();
                order.setId(UUID.randomUUID());
                return order;
            });

            when(orderItemRepository.saveAll(anyList())).thenAnswer(invocation -> {
                List<OrderItem> items = invocation.getArgument(0);
                items.forEach(item -> item.setId(UUID.randomUUID()));
                return items;
            });

            // Act
            OrderDetailResponse response = orderService.createOrder(userId, request);

            // Assert
            assertThat(response).isNotNull();
            assertThat(response.orderNumber()).startsWith("ORD-");
            assertThat(response.status()).isEqualTo(OrderStatus.CONFIRMED);
            assertThat(response.paymentMethod()).isEqualTo(PaymentMethod.STRIPE);
            assertThat(response.paymentStatus()).isEqualTo(PaymentStatus.PAID);

            // 2 items * 2.500.000 = 5.000.000 subtotal
            assertThat(response.subtotalAmount()).isEqualByComparingTo("5000000");
            assertThat(response.shippingFee()).isEqualByComparingTo("30000");
            // 5.000.000 * 0.08 = 400.000 tax
            assertThat(response.taxAmount()).isEqualByComparingTo("400000");
            // 5.000.000 + 30.000 + 400.000 = 5.430.000 total
            assertThat(response.totalAmount()).isEqualByComparingTo("5430000");

            // Shipping Address snapshot assertion
            assertThat(response.shippingAddress().fullName()).isEqualTo("Hồ Gia Bảo");
            assertThat(response.shippingAddress().phoneNumber()).isEqualTo("+84901234567");
            assertThat(response.shippingAddress().streetAddress()).isEqualTo("123 Nguyễn Huệ");
            assertThat(response.shippingAddress().ward()).isEqualTo("Phường Bến Nghé");
            assertThat(response.shippingAddress().state()).isEqualTo("Quận 1");
            assertThat(response.shippingAddress().city()).isEqualTo("TP.HCM");
            assertThat(response.shippingAddress().zipCode()).isEqualTo("70000");

            // Order Items assertion
            assertThat(response.items()).hasSize(1);
            assertThat(response.items().get(0).productId()).isEqualTo(productId);
            assertThat(response.items().get(0).productName()).isEqualTo("Wireless Bluetooth Headphones");
            assertThat(response.items().get(0).price()).isEqualByComparingTo("2500000");
            assertThat(response.items().get(0).quantity()).isEqualTo(2);
            assertThat(response.items().get(0).subtotal()).isEqualByComparingTo("5000000");
            assertThat(response.items().get(0).productImage()).isEqualTo("https://cdn.example.com/products/headphones.jpg");

            // Verifications
            verify(productService).deductStock(productId, 2);
            verify(cartService).removePurchasedItems(userId, cartItemUuids);

            ArgumentCaptor<Order> orderCaptor = ArgumentCaptor.forClass(Order.class);
            verify(orderRepository).save(orderCaptor.capture());
            Order capturedOrder = orderCaptor.getValue();
            assertThat(capturedOrder.getConfirmedAt()).isNotNull();
            assertThat(capturedOrder.getStatus()).isEqualTo(OrderStatus.CONFIRMED);
        }

        @Test
        @DisplayName("Should deduct stock in ascending order of productId to prevent deadlock")
        void shouldDeductStockInAscendingOrderOfProductIdToPreventDeadlock() {
            // Arrange
            UUID smallerId = UUID.fromString("00000000-0000-0000-0000-000000000001");
            UUID largerId = UUID.fromString("00000000-0000-0000-0000-000000000002");

            Product p1 = Product.builder().id(largerId).name("Product Larger").price(new BigDecimal("100000")).stock(10).active(true).build();
            Product p2 = Product.builder().id(smallerId).name("Product Smaller").price(new BigDecimal("200000")).stock(10).active(true).build();

            UUID cartItem1Id = UUID.randomUUID();
            UUID cartItem2Id = UUID.randomUUID();

            CartItem item1 = CartItem.builder().id(cartItem1Id).product(p1).quantity(1).build();
            CartItem item2 = CartItem.builder().id(cartItem2Id).product(p2).quantity(2).build();

            // List is passed with largerId first
            List<UUID> cartItemUuids = List.of(cartItem1Id, cartItem2Id);
            List<String> rawIds = List.of(cartItem1Id.toString(), cartItem2Id.toString());
            CreateOrderRequest request = new CreateOrderRequest(rawAddressId, PaymentMethod.COD, rawIds);

            when(cartService.getCartItemsForCheckout(userId, cartItemUuids)).thenReturn(List.of(item1, item2));
            when(addressService.getAddressById(userId, addressId)).thenReturn(sampleAddress);
            when(userService.getReferenceById(userId)).thenReturn(sampleUser);
            when(orderRepository.save(any(Order.class))).thenAnswer(invocation -> invocation.getArgument(0));
            when(orderItemRepository.saveAll(anyList())).thenAnswer(invocation -> invocation.getArgument(0));

            // Act
            orderService.createOrder(userId, request);

            // Assert: verify stock deduction happened in ascending order of productId
            org.mockito.InOrder inOrder = inOrder(productService);
            inOrder.verify(productService).deductStock(smallerId, 2);
            inOrder.verify(productService).deductStock(largerId, 1);
        }

        @Test
        @DisplayName("Should throw ADDRESS_NOT_FOUND when addressId format is invalid")
        void shouldThrowAddressNotFound_whenAddressIdInvalid() {
            // Arrange
            CreateOrderRequest request = new CreateOrderRequest("invalid-uuid", PaymentMethod.STRIPE, rawCartItemIds);

            // Act & Assert
            assertThatThrownBy(() -> orderService.createOrder(userId, request))
                    .isInstanceOf(AppException.class)
                    .extracting(e -> ((AppException) e).getErrorCode())
                    .isEqualTo(ErrorCode.ADDRESS_NOT_FOUND);

            verify(orderRepository, never()).save(any());
        }

        @Test
        @DisplayName("Should throw CART_ITEM_NOT_FOUND when cartItemId format is invalid")
        void shouldThrowCartItemNotFound_whenCartItemIdInvalid() {
            // Arrange
            CreateOrderRequest request = new CreateOrderRequest(rawAddressId, PaymentMethod.STRIPE, List.of("invalid-uuid"));

            // Act & Assert
            assertThatThrownBy(() -> orderService.createOrder(userId, request))
                    .isInstanceOf(AppException.class)
                    .extracting(e -> ((AppException) e).getErrorCode())
                    .isEqualTo(ErrorCode.CART_ITEM_NOT_FOUND);

            verify(orderRepository, never()).save(any());
        }

        @Test
        @DisplayName("Should throw CART_EMPTY when cart service throws CART_EMPTY")
        void shouldThrowCartEmpty_whenCartServiceThrowsCartEmpty() {
            // Arrange
            List<UUID> cartItemUuids = List.of(cartItemId);
            CreateOrderRequest request = new CreateOrderRequest(rawAddressId, PaymentMethod.STRIPE, rawCartItemIds);

            when(cartService.getCartItemsForCheckout(userId, cartItemUuids))
                    .thenThrow(new AppException(ErrorCode.CART_EMPTY));

            // Act & Assert
            assertThatThrownBy(() -> orderService.createOrder(userId, request))
                    .isInstanceOf(AppException.class)
                    .extracting(e -> ((AppException) e).getErrorCode())
                    .isEqualTo(ErrorCode.CART_EMPTY);

            verify(orderRepository, never()).save(any());
            verify(productService, never()).deductStock(any(), anyInt());
        }

        @Test
        @DisplayName("Should throw CART_ITEM_NOT_FOUND when cart service throws CART_ITEM_NOT_FOUND")
        void shouldThrowCartItemNotFound_whenCartServiceThrowsCartItemNotFound() {
            // Arrange
            List<UUID> cartItemUuids = List.of(cartItemId);
            CreateOrderRequest request = new CreateOrderRequest(rawAddressId, PaymentMethod.STRIPE, rawCartItemIds);

            when(cartService.getCartItemsForCheckout(userId, cartItemUuids))
                    .thenThrow(new AppException(ErrorCode.CART_ITEM_NOT_FOUND));

            // Act & Assert
            assertThatThrownBy(() -> orderService.createOrder(userId, request))
                    .isInstanceOf(AppException.class)
                    .extracting(e -> ((AppException) e).getErrorCode())
                    .isEqualTo(ErrorCode.CART_ITEM_NOT_FOUND);

            verify(orderRepository, never()).save(any());
        }

        @Test
        @DisplayName("Should throw ADDRESS_NOT_FOUND when address service throws ADDRESS_NOT_FOUND")
        void shouldThrowAddressNotFound_whenAddressServiceThrowsAddressNotFound() {
            // Arrange
            List<UUID> cartItemUuids = List.of(cartItemId);
            CreateOrderRequest request = new CreateOrderRequest(rawAddressId, PaymentMethod.STRIPE, rawCartItemIds);

            when(cartService.getCartItemsForCheckout(userId, cartItemUuids)).thenReturn(List.of(sampleCartItem));
            when(addressService.getAddressById(userId, addressId))
                    .thenThrow(new AppException(ErrorCode.ADDRESS_NOT_FOUND));

            // Act & Assert
            assertThatThrownBy(() -> orderService.createOrder(userId, request))
                    .isInstanceOf(AppException.class)
                    .extracting(e -> ((AppException) e).getErrorCode())
                    .isEqualTo(ErrorCode.ADDRESS_NOT_FOUND);

            verify(orderRepository, never()).save(any());
        }

        @Test
        @DisplayName("Should throw PRODUCT_NOT_AVAILABLE when product is inactive")
        void shouldThrowProductNotAvailable_whenProductIsInactive() {
            // Arrange
            sampleProduct.setActive(false);
            List<UUID> cartItemUuids = List.of(cartItemId);
            CreateOrderRequest request = new CreateOrderRequest(rawAddressId, PaymentMethod.STRIPE, rawCartItemIds);

            when(cartService.getCartItemsForCheckout(userId, cartItemUuids)).thenReturn(List.of(sampleCartItem));
            when(addressService.getAddressById(userId, addressId)).thenReturn(sampleAddress);

            // Act & Assert
            assertThatThrownBy(() -> orderService.createOrder(userId, request))
                    .isInstanceOf(AppException.class)
                    .extracting(e -> ((AppException) e).getErrorCode())
                    .isEqualTo(ErrorCode.PRODUCT_NOT_AVAILABLE);

            verify(orderRepository, never()).save(any());
            verify(productService, never()).deductStock(any(), anyInt());
        }

        @Test
        @DisplayName("Should throw PRODUCT_NOT_AVAILABLE when category is inactive")
        void shouldThrowProductNotAvailable_whenCategoryIsInactive() {
            // Arrange
            sampleCategory.setActive(false);
            List<UUID> cartItemUuids = List.of(cartItemId);
            CreateOrderRequest request = new CreateOrderRequest(rawAddressId, PaymentMethod.STRIPE, rawCartItemIds);

            when(cartService.getCartItemsForCheckout(userId, cartItemUuids)).thenReturn(List.of(sampleCartItem));
            when(addressService.getAddressById(userId, addressId)).thenReturn(sampleAddress);

            // Act & Assert
            assertThatThrownBy(() -> orderService.createOrder(userId, request))
                    .isInstanceOf(AppException.class)
                    .extracting(e -> ((AppException) e).getErrorCode())
                    .isEqualTo(ErrorCode.PRODUCT_NOT_AVAILABLE);

            verify(orderRepository, never()).save(any());
            verify(productService, never()).deductStock(any(), anyInt());
        }

        @Test
        @DisplayName("Should throw INSUFFICIENT_STOCK when product service throws INSUFFICIENT_STOCK")
        void shouldThrowInsufficientStock_whenProductServiceThrowsInsufficientStock() {
            // Arrange
            List<UUID> cartItemUuids = List.of(cartItemId);
            CreateOrderRequest request = new CreateOrderRequest(rawAddressId, PaymentMethod.STRIPE, rawCartItemIds);

            when(cartService.getCartItemsForCheckout(userId, cartItemUuids)).thenReturn(List.of(sampleCartItem));
            when(addressService.getAddressById(userId, addressId)).thenReturn(sampleAddress);
            doThrow(new AppException(ErrorCode.INSUFFICIENT_STOCK))
                    .when(productService).deductStock(productId, 2);

            // Act & Assert
            assertThatThrownBy(() -> orderService.createOrder(userId, request))
                    .isInstanceOf(AppException.class)
                    .extracting(e -> ((AppException) e).getErrorCode())
                    .isEqualTo(ErrorCode.INSUFFICIENT_STOCK);

            verify(orderRepository, never()).save(any());
        }
    }

    @Nested
    @DisplayName("Get My Orders Tests")
    class GetMyOrders {

        @Test
        @DisplayName("Should return empty list when user has no orders")
        void shouldReturnEmptyList_whenUserHasNoOrders() {
            // Arrange
            when(orderRepository.findByUserIdOrderByCreatedAtDesc(userId)).thenReturn(List.of());

            // Act
            List<OrderSummaryResponse> result = orderService.getMyOrders(userId);

            // Assert
            assertThat(result).isEmpty();
            verify(orderItemRepository, never()).findByOrderIdInOrderByIdAsc(anyList());
        }

        @Test
        @DisplayName("Should return order summaries successfully with batch items and thumbnail URLs")
        void shouldReturnOrderSummariesSuccessfully() {
            // Arrange
            UUID order1Id = UUID.randomUUID();
            UUID order2Id = UUID.randomUUID();

            Order order1 = Order.builder()
                    .id(order1Id)
                    .orderNumber("ORD-20261012-111111")
                    .status(OrderStatus.CONFIRMED)
                    .paymentMethod(PaymentMethod.STRIPE)
                    .paymentStatus(PaymentStatus.PAID)
                    .totalAmount(new BigDecimal("5000000"))
                    .build();

            Order order2 = Order.builder()
                    .id(order2Id)
                    .orderNumber("ORD-20261012-222222")
                    .status(OrderStatus.DELIVERED)
                    .paymentMethod(PaymentMethod.COD)
                    .paymentStatus(PaymentStatus.PAID)
                    .totalAmount(new BigDecimal("1500000"))
                    .build();

            OrderItem item1 = OrderItem.builder()
                    .id(UUID.randomUUID())
                    .order(order1)
                    .productName("Wireless Headphones")
                    .productImage("products/headphones.jpg")
                    .quantity(2)
                    .build();

            OrderItem item2 = OrderItem.builder()
                    .id(UUID.randomUUID())
                    .order(order1)
                    .productName("Protective Case")
                    .productImage("products/case.jpg")
                    .quantity(1)
                    .build();

            OrderItem item3 = OrderItem.builder()
                    .id(UUID.randomUUID())
                    .order(order2)
                    .productName("Wireless Mouse")
                    .productImage("products/mouse.jpg")
                    .quantity(1)
                    .build();

            when(orderRepository.findByUserIdOrderByCreatedAtDesc(userId)).thenReturn(List.of(order1, order2));
            when(orderItemRepository.findByOrderIdInOrderByIdAsc(List.of(order1Id, order2Id)))
                    .thenReturn(List.of(item1, item2, item3));
            when(objectStorageService.getPublicUrl("products/headphones.jpg"))
                    .thenReturn("https://cdn.example.com/products/headphones.jpg");
            when(objectStorageService.getPublicUrl("products/mouse.jpg"))
                    .thenReturn("https://cdn.example.com/products/mouse.jpg");

            // Act
            List<OrderSummaryResponse> result = orderService.getMyOrders(userId);

            // Assert
            assertThat(result).hasSize(2);

            OrderSummaryResponse summary1 = result.get(0);
            assertThat(summary1.id()).isEqualTo(order1Id);
            assertThat(summary1.orderNumber()).isEqualTo("ORD-20261012-111111");
            assertThat(summary1.status()).isEqualTo(OrderStatus.CONFIRMED);
            assertThat(summary1.paymentMethod()).isEqualTo(PaymentMethod.STRIPE);
            assertThat(summary1.paymentStatus()).isEqualTo(PaymentStatus.PAID);
            assertThat(summary1.totalAmount()).isEqualByComparingTo("5000000");
            assertThat(summary1.totalItems()).isEqualTo(3); // 2 + 1
            assertThat(summary1.firstItemName()).isEqualTo("Wireless Headphones");
            assertThat(summary1.firstItemImage()).isEqualTo("https://cdn.example.com/products/headphones.jpg");
            assertThat(summary1.hasReviewed()).isFalse();

            OrderSummaryResponse summary2 = result.get(1);
            assertThat(summary2.id()).isEqualTo(order2Id);
            assertThat(summary2.orderNumber()).isEqualTo("ORD-20261012-222222");
            assertThat(summary2.status()).isEqualTo(OrderStatus.DELIVERED);
            assertThat(summary2.paymentMethod()).isEqualTo(PaymentMethod.COD);
            assertThat(summary2.paymentStatus()).isEqualTo(PaymentStatus.PAID);
            assertThat(summary2.totalAmount()).isEqualByComparingTo("1500000");
            assertThat(summary2.totalItems()).isEqualTo(1);
            assertThat(summary2.firstItemName()).isEqualTo("Wireless Mouse");
            assertThat(summary2.firstItemImage()).isEqualTo("https://cdn.example.com/products/mouse.jpg");
            assertThat(summary2.hasReviewed()).isFalse();
        }
    }

    @Nested
    @DisplayName("Get Order Detail Tests")
    class GetOrderDetail {

        @Test
        @DisplayName("Should throw ORDER_NOT_FOUND when orderId format is invalid")
        void shouldThrowOrderNotFound_whenOrderIdIsInvalid() {
            // Act & Assert
            assertThatThrownBy(() -> orderService.getOrderDetail(userId, "invalid-uuid"))
                    .isInstanceOf(AppException.class)
                    .extracting(e -> ((AppException) e).getErrorCode())
                    .isEqualTo(ErrorCode.ORDER_NOT_FOUND);

            verify(orderRepository, never()).findByIdAndUserId(any(), any());
        }

        @Test
        @DisplayName("Should throw ORDER_NOT_FOUND when order does not exist or belongs to another user (IDOR protection)")
        void shouldThrowOrderNotFound_whenOrderDoesNotExistOrBelongsToAnotherUser() {
            // Arrange
            UUID orderId = UUID.randomUUID();
            when(orderRepository.findByIdAndUserId(orderId, userId)).thenReturn(Optional.empty());

            // Act & Assert
            assertThatThrownBy(() -> orderService.getOrderDetail(userId, orderId.toString()))
                    .isInstanceOf(AppException.class)
                    .extracting(e -> ((AppException) e).getErrorCode())
                    .isEqualTo(ErrorCode.ORDER_NOT_FOUND);

            verify(orderItemRepository, never()).findByOrderIdOrderByIdAsc(any());
        }

        @Test
        @DisplayName("Should return order detail successfully when order belongs to user")
        void shouldReturnOrderDetailSuccessfully() {
            // Arrange
            UUID orderId = UUID.randomUUID();
            Order order = Order.builder()
                    .id(orderId)
                    .user(sampleUser)
                    .orderNumber("ORD-20261012-999999")
                    .status(OrderStatus.CONFIRMED)
                    .paymentMethod(PaymentMethod.STRIPE)
                    .paymentStatus(PaymentStatus.PAID)
                    .subtotalAmount(new BigDecimal("5000000"))
                    .shippingFee(new BigDecimal("30000"))
                    .taxAmount(new BigDecimal("400000"))
                    .totalAmount(new BigDecimal("5430000"))
                    .shippingFullName("Hồ Gia Bảo")
                    .shippingPhoneNumber("+84901234567")
                    .shippingStreetAddress("123 Nguyễn Huệ")
                    .shippingWard("Phường Bến Nghé")
                    .shippingState("Quận 1")
                    .shippingCity("TP.HCM")
                    .shippingZipCode("70000")
                    .confirmedAt(Instant.now())
                    .build();

            OrderItem item = OrderItem.builder()
                    .id(UUID.randomUUID())
                    .order(order)
                    .product(sampleProduct)
                    .productName("Wireless Bluetooth Headphones")
                    .price(new BigDecimal("2500000"))
                    .quantity(2)
                    .subtotal(new BigDecimal("5000000"))
                    .productImage("products/headphones.jpg")
                    .build();

            when(orderRepository.findByIdAndUserId(orderId, userId)).thenReturn(Optional.of(order));
            when(orderItemRepository.findByOrderIdOrderByIdAsc(orderId)).thenReturn(List.of(item));
            when(objectStorageService.getPublicUrl("products/headphones.jpg"))
                    .thenReturn("https://cdn.example.com/products/headphones.jpg");

            // Act
            OrderDetailResponse response = orderService.getOrderDetail(userId, orderId.toString());

            // Assert
            assertThat(response).isNotNull();
            assertThat(response.id()).isEqualTo(orderId);
            assertThat(response.orderNumber()).isEqualTo("ORD-20261012-999999");
            assertThat(response.status()).isEqualTo(OrderStatus.CONFIRMED);
            assertThat(response.paymentMethod()).isEqualTo(PaymentMethod.STRIPE);
            assertThat(response.paymentStatus()).isEqualTo(PaymentStatus.PAID);
            assertThat(response.subtotalAmount()).isEqualByComparingTo("5000000");
            assertThat(response.shippingFee()).isEqualByComparingTo("30000");
            assertThat(response.taxAmount()).isEqualByComparingTo("400000");
            assertThat(response.totalAmount()).isEqualByComparingTo("5430000");
            assertThat(response.hasReviewed()).isFalse();

            // Shipping Address snapshot assertion
            assertThat(response.shippingAddress().fullName()).isEqualTo("Hồ Gia Bảo");
            assertThat(response.shippingAddress().phoneNumber()).isEqualTo("+84901234567");
            assertThat(response.shippingAddress().streetAddress()).isEqualTo("123 Nguyễn Huệ");
            assertThat(response.shippingAddress().ward()).isEqualTo("Phường Bến Nghé");
            assertThat(response.shippingAddress().state()).isEqualTo("Quận 1");
            assertThat(response.shippingAddress().city()).isEqualTo("TP.HCM");
            assertThat(response.shippingAddress().zipCode()).isEqualTo("70000");

            // Order Items assertion
            assertThat(response.items()).hasSize(1);
            assertThat(response.items().get(0).productName()).isEqualTo("Wireless Bluetooth Headphones");
            assertThat(response.items().get(0).price()).isEqualByComparingTo("2500000");
            assertThat(response.items().get(0).quantity()).isEqualTo(2);
            assertThat(response.items().get(0).subtotal()).isEqualByComparingTo("5000000");
            assertThat(response.items().get(0).productImage()).isEqualTo("https://cdn.example.com/products/headphones.jpg");
        }
    }

    @Nested
    @DisplayName("Cancel Order Tests")
    class CancelOrder {

        @Test
        @DisplayName("Should throw ORDER_NOT_FOUND when orderId format is invalid")
        void shouldThrowOrderNotFound_whenOrderIdIsInvalid() {
            // Act & Assert
            assertThatThrownBy(() -> orderService.cancelOrder(userId, "invalid-uuid"))
                    .isInstanceOf(AppException.class)
                    .extracting(e -> ((AppException) e).getErrorCode())
                    .isEqualTo(ErrorCode.ORDER_NOT_FOUND);

            verify(orderRepository, never()).findByIdAndUserId(any(), any());
            verify(productService, never()).restoreStock(any(), anyInt());
        }

        @Test
        @DisplayName("Should throw ORDER_NOT_FOUND when order does not exist or belongs to another user (IDOR protection)")
        void shouldThrowOrderNotFound_whenOrderDoesNotExistOrBelongsToAnotherUser() {
            // Arrange
            UUID orderId = UUID.randomUUID();
            when(orderRepository.findByIdAndUserId(orderId, userId)).thenReturn(Optional.empty());

            // Act & Assert
            assertThatThrownBy(() -> orderService.cancelOrder(userId, orderId.toString()))
                    .isInstanceOf(AppException.class)
                    .extracting(e -> ((AppException) e).getErrorCode())
                    .isEqualTo(ErrorCode.ORDER_NOT_FOUND);

            verify(productService, never()).restoreStock(any(), anyInt());
        }

        @Test
        @DisplayName("Should throw ORDER_CANNOT_BE_CANCELLED when order status is SHIPPED")
        void shouldThrowOrderCannotBeCancelled_whenOrderStatusIsShipped() {
            // Arrange
            UUID orderId = UUID.randomUUID();
            Order order = Order.builder()
                    .id(orderId)
                    .status(OrderStatus.SHIPPED)
                    .build();

            when(orderRepository.findByIdAndUserId(orderId, userId)).thenReturn(Optional.of(order));

            // Act & Assert
            assertThatThrownBy(() -> orderService.cancelOrder(userId, orderId.toString()))
                    .isInstanceOf(AppException.class)
                    .extracting(e -> ((AppException) e).getErrorCode())
                    .isEqualTo(ErrorCode.ORDER_CANNOT_BE_CANCELLED);

            verify(productService, never()).restoreStock(any(), anyInt());
            verify(orderRepository, never()).save(any());
        }

        @Test
        @DisplayName("Should throw ORDER_CANNOT_BE_CANCELLED when order status is DELIVERED")
        void shouldThrowOrderCannotBeCancelled_whenOrderStatusIsDelivered() {
            // Arrange
            UUID orderId = UUID.randomUUID();
            Order order = Order.builder()
                    .id(orderId)
                    .status(OrderStatus.DELIVERED)
                    .build();

            when(orderRepository.findByIdAndUserId(orderId, userId)).thenReturn(Optional.of(order));

            // Act & Assert
            assertThatThrownBy(() -> orderService.cancelOrder(userId, orderId.toString()))
                    .isInstanceOf(AppException.class)
                    .extracting(e -> ((AppException) e).getErrorCode())
                    .isEqualTo(ErrorCode.ORDER_CANNOT_BE_CANCELLED);

            verify(productService, never()).restoreStock(any(), anyInt());
            verify(orderRepository, never()).save(any());
        }

        @Test
        @DisplayName("Should throw ORDER_CANNOT_BE_CANCELLED when order status is already CANCELLED")
        void shouldThrowOrderCannotBeCancelled_whenOrderStatusIsAlreadyCancelled() {
            // Arrange
            UUID orderId = UUID.randomUUID();
            Order order = Order.builder()
                    .id(orderId)
                    .status(OrderStatus.CANCELLED)
                    .build();

            when(orderRepository.findByIdAndUserId(orderId, userId)).thenReturn(Optional.of(order));

            // Act & Assert
            assertThatThrownBy(() -> orderService.cancelOrder(userId, orderId.toString()))
                    .isInstanceOf(AppException.class)
                    .extracting(e -> ((AppException) e).getErrorCode())
                    .isEqualTo(ErrorCode.ORDER_CANNOT_BE_CANCELLED);

            verify(productService, never()).restoreStock(any(), anyInt());
            verify(orderRepository, never()).save(any());
        }

        @Test
        @DisplayName("Should cancel order successfully and restore stock in ascending order of productId")
        void shouldCancelOrderSuccessfully_andRestoreStockInLockOrder() {
            // Arrange
            UUID orderId = UUID.randomUUID();
            UUID smallerId = UUID.fromString("00000000-0000-0000-0000-000000000001");
            UUID largerId = UUID.fromString("00000000-0000-0000-0000-000000000002");

            Product p1 = Product.builder().id(largerId).name("Larger Product").thumbnailKey("products/p1.jpg").build();
            Product p2 = Product.builder().id(smallerId).name("Smaller Product").thumbnailKey("products/p2.jpg").build();

            Order order = Order.builder()
                    .id(orderId)
                    .orderNumber("ORD-20261012-CANCEL")
                    .status(OrderStatus.CONFIRMED)
                    .paymentMethod(PaymentMethod.STRIPE)
                    .paymentStatus(PaymentStatus.PAID)
                    .subtotalAmount(new BigDecimal("300000"))
                    .shippingFee(new BigDecimal("30000"))
                    .taxAmount(new BigDecimal("24000"))
                    .totalAmount(new BigDecimal("354000"))
                    .shippingFullName("Hồ Gia Bảo")
                    .shippingPhoneNumber("+84901234567")
                    .shippingStreetAddress("123 Nguyễn Huệ")
                    .shippingWard("Phường Bến Nghé")
                    .shippingState("Quận 1")
                    .shippingCity("TP.HCM")
                    .build();

            // Return items unordered (larger product first)
            OrderItem item1 = OrderItem.builder().id(UUID.randomUUID()).order(order).product(p1).productName("Larger Product").quantity(1).price(new BigDecimal("200000")).subtotal(new BigDecimal("200000")).productImage("products/p1.jpg").build();
            OrderItem item2 = OrderItem.builder().id(UUID.randomUUID()).order(order).product(p2).productName("Smaller Product").quantity(2).price(new BigDecimal("50000")).subtotal(new BigDecimal("100000")).productImage("products/p2.jpg").build();

            when(orderRepository.findByIdAndUserId(orderId, userId)).thenReturn(Optional.of(order));
            when(orderItemRepository.findByOrderIdOrderByIdAsc(orderId)).thenReturn(List.of(item1, item2));
            when(orderRepository.save(any(Order.class))).thenAnswer(invocation -> invocation.getArgument(0));
            when(objectStorageService.getPublicUrl("products/p1.jpg")).thenReturn("https://cdn.example.com/p1.jpg");
            when(objectStorageService.getPublicUrl("products/p2.jpg")).thenReturn("https://cdn.example.com/p2.jpg");

            // Act
            OrderDetailResponse response = orderService.cancelOrder(userId, orderId.toString());

            // Assert
            assertThat(response).isNotNull();
            assertThat(response.id()).isEqualTo(orderId);
            assertThat(response.status()).isEqualTo(OrderStatus.CANCELLED);
            assertThat(response.cancelledAt()).isNotNull();

            // Verify stock restoration was invoked in ascending order of productId (lock ordering)
            org.mockito.InOrder inOrder = inOrder(productService);
            inOrder.verify(productService).restoreStock(smallerId, 2);
            inOrder.verify(productService).restoreStock(largerId, 1);

            verify(orderRepository).save(order);
        }
    }

    @Nested
    @DisplayName("Get All Orders For Admin Tests")
    class GetAllOrdersForAdmin {

        @Test
        @DisplayName("Should return empty list when no orders exist in system")
        void shouldReturnEmptyList_whenNoOrdersExistInSystem() {
            // Arrange
            when(orderRepository.findAllByOrderByCreatedAtDesc()).thenReturn(List.of());

            // Act
            List<AdminOrderSummaryResponse> result = orderService.getAllOrdersForAdmin();

            // Assert
            assertThat(result).isEmpty();
            verify(orderItemRepository, never()).findByOrderIdInOrderByIdAsc(anyList());
        }

        @Test
        @DisplayName("Should return all orders for admin successfully with batch items and customer info")
        void shouldReturnAllOrdersForAdminSuccessfully() {
            // Arrange
            UUID order1Id = UUID.randomUUID();
            UUID order2Id = UUID.randomUUID();

            User user1 = User.builder()
                    .id(UUID.randomUUID())
                    .name("Nguyễn Văn A")
                    .email("nguyenvana@example.com")
                    .build();

            User user2 = User.builder()
                    .id(UUID.randomUUID())
                    .name("Trần Thị B")
                    .email("tranthib@example.com")
                    .build();

            Order order1 = Order.builder()
                    .id(order1Id)
                    .user(user1)
                    .orderNumber("ORD-20261012-ADM1")
                    .status(OrderStatus.CONFIRMED)
                    .paymentMethod(PaymentMethod.STRIPE)
                    .paymentStatus(PaymentStatus.PAID)
                    .totalAmount(new BigDecimal("5000000"))
                    .build();

            Order order2 = Order.builder()
                    .id(order2Id)
                    .user(user2)
                    .orderNumber("ORD-20261012-ADM2")
                    .status(OrderStatus.DELIVERED)
                    .paymentMethod(PaymentMethod.COD)
                    .paymentStatus(PaymentStatus.PAID)
                    .totalAmount(new BigDecimal("1500000"))
                    .build();

            OrderItem item1 = OrderItem.builder()
                    .id(UUID.randomUUID())
                    .order(order1)
                    .productName("Wireless Headphones")
                    .productImage("products/headphones.jpg")
                    .quantity(2)
                    .build();

            OrderItem item2 = OrderItem.builder()
                    .id(UUID.randomUUID())
                    .order(order1)
                    .productName("Protective Case")
                    .productImage("products/case.jpg")
                    .quantity(1)
                    .build();

            OrderItem item3 = OrderItem.builder()
                    .id(UUID.randomUUID())
                    .order(order2)
                    .productName("Wireless Mouse")
                    .productImage("products/mouse.jpg")
                    .quantity(1)
                    .build();

            when(orderRepository.findAllByOrderByCreatedAtDesc()).thenReturn(List.of(order1, order2));
            when(orderItemRepository.findByOrderIdInOrderByIdAsc(List.of(order1Id, order2Id)))
                    .thenReturn(List.of(item1, item2, item3));
            when(objectStorageService.getPublicUrl("products/headphones.jpg"))
                    .thenReturn("https://cdn.example.com/products/headphones.jpg");
            when(objectStorageService.getPublicUrl("products/mouse.jpg"))
                    .thenReturn("https://cdn.example.com/products/mouse.jpg");

            // Act
            List<AdminOrderSummaryResponse> result = orderService.getAllOrdersForAdmin();

            // Assert
            assertThat(result).hasSize(2);

            AdminOrderSummaryResponse summary1 = result.get(0);
            assertThat(summary1.id()).isEqualTo(order1Id);
            assertThat(summary1.orderNumber()).isEqualTo("ORD-20261012-ADM1");
            assertThat(summary1.customer().name()).isEqualTo("Nguyễn Văn A");
            assertThat(summary1.customer().email()).isEqualTo("nguyenvana@example.com");
            assertThat(summary1.status()).isEqualTo(OrderStatus.CONFIRMED);
            assertThat(summary1.paymentMethod()).isEqualTo(PaymentMethod.STRIPE);
            assertThat(summary1.paymentStatus()).isEqualTo(PaymentStatus.PAID);
            assertThat(summary1.totalAmount()).isEqualByComparingTo("5000000");
            assertThat(summary1.totalItems()).isEqualTo(3);
            assertThat(summary1.firstItemName()).isEqualTo("Wireless Headphones");
            assertThat(summary1.firstItemImage()).isEqualTo("https://cdn.example.com/products/headphones.jpg");

            AdminOrderSummaryResponse summary2 = result.get(1);
            assertThat(summary2.id()).isEqualTo(order2Id);
            assertThat(summary2.orderNumber()).isEqualTo("ORD-20261012-ADM2");
            assertThat(summary2.customer().name()).isEqualTo("Trần Thị B");
            assertThat(summary2.customer().email()).isEqualTo("tranthib@example.com");
            assertThat(summary2.status()).isEqualTo(OrderStatus.DELIVERED);
            assertThat(summary2.paymentMethod()).isEqualTo(PaymentMethod.COD);
            assertThat(summary2.paymentStatus()).isEqualTo(PaymentStatus.PAID);
            assertThat(summary2.totalAmount()).isEqualByComparingTo("1500000");
            assertThat(summary2.totalItems()).isEqualTo(1);
            assertThat(summary2.firstItemName()).isEqualTo("Wireless Mouse");
            assertThat(summary2.firstItemImage()).isEqualTo("https://cdn.example.com/products/mouse.jpg");
        }
    }

    @Nested
    @DisplayName("Get Order Detail For Admin Tests")
    class GetOrderDetailForAdmin {

        @Test
        @DisplayName("Should throw AppException when order id is invalid format")
        void shouldThrowAppException_whenOrderIdIsInvalidFormat() {
            // Act & Assert
            assertThatThrownBy(() -> orderService.getOrderDetailForAdmin("invalid-uuid"))
                    .isInstanceOf(AppException.class)
                    .extracting("errorCode")
                    .isEqualTo(ErrorCode.ORDER_NOT_FOUND);

            verify(orderRepository, never()).findWithUserById(any());
        }

        @Test
        @DisplayName("Should throw AppException when order does not exist")
        void shouldThrowAppException_whenOrderDoesNotExist() {
            // Arrange
            UUID orderId = UUID.randomUUID();
            when(orderRepository.findWithUserById(orderId)).thenReturn(Optional.empty());

            // Act & Assert
            assertThatThrownBy(() -> orderService.getOrderDetailForAdmin(orderId.toString()))
                    .isInstanceOf(AppException.class)
                    .extracting("errorCode")
                    .isEqualTo(ErrorCode.ORDER_NOT_FOUND);

            verify(orderItemRepository, never()).findByOrderIdOrderByIdAsc(any());
        }

        @Test
        @DisplayName("Should return admin order detail successfully when order exists")
        void shouldReturnAdminOrderDetailSuccessfully_whenOrderExists() {
            // Arrange
            UUID orderId = UUID.randomUUID();
            UUID customerId = UUID.randomUUID();
            Instant now = Instant.now();

            User user = User.builder()
                    .id(customerId)
                    .name("Hồ Gia Bảo")
                    .email("customer@example.com")
                    .build();

            Order order = Order.builder()
                    .id(orderId)
                    .user(user)
                    .orderNumber("ORD-20261012-DET1")
                    .status(OrderStatus.CONFIRMED)
                    .paymentMethod(PaymentMethod.STRIPE)
                    .paymentStatus(PaymentStatus.PAID)
                    .subtotalAmount(new BigDecimal("5000000"))
                    .shippingFee(new BigDecimal("30000"))
                    .taxAmount(new BigDecimal("400000"))
                    .totalAmount(new BigDecimal("5430000"))
                    .shippingFullName("Hồ Gia Bảo")
                    .shippingPhoneNumber("+84901234567")
                    .shippingStreetAddress("123 Nguyễn Huệ")
                    .shippingWard("Phường Bến Nghé")
                    .shippingState("Quận 1")
                    .shippingCity("TP.HCM")
                    .shippingZipCode("70000")
                    .confirmedAt(now)
                    .build();

            Product product = Product.builder()
                    .id(UUID.randomUUID())
                    .build();

            OrderItem item = OrderItem.builder()
                    .id(UUID.randomUUID())
                    .order(order)
                    .product(product)
                    .productName("Wireless Bluetooth Headphones")
                    .price(new BigDecimal("2500000"))
                    .quantity(2)
                    .subtotal(new BigDecimal("5000000"))
                    .productImage("products/headphones.jpg")
                    .build();

            when(orderRepository.findWithUserById(orderId)).thenReturn(Optional.of(order));
            when(orderItemRepository.findByOrderIdOrderByIdAsc(orderId)).thenReturn(List.of(item));
            when(objectStorageService.getPublicUrl("products/headphones.jpg"))
                    .thenReturn("https://cdn.example.com/products/headphones.jpg");

            // Act
            AdminOrderDetailResponse result = orderService.getOrderDetailForAdmin(orderId.toString());

            // Assert
            assertThat(result).isNotNull();
            assertThat(result.id()).isEqualTo(orderId);
            assertThat(result.orderNumber()).isEqualTo("ORD-20261012-DET1");
            assertThat(result.status()).isEqualTo(OrderStatus.CONFIRMED);
            assertThat(result.paymentMethod()).isEqualTo(PaymentMethod.STRIPE);
            assertThat(result.paymentStatus()).isEqualTo(PaymentStatus.PAID);
            assertThat(result.subtotalAmount()).isEqualByComparingTo("5000000");
            assertThat(result.shippingFee()).isEqualByComparingTo("30000");
            assertThat(result.taxAmount()).isEqualByComparingTo("400000");
            assertThat(result.totalAmount()).isEqualByComparingTo("5430000");
            assertThat(result.confirmedAt()).isEqualTo(now);

            // Customer
            assertThat(result.customer()).isNotNull();
            assertThat(result.customer().id()).isEqualTo(customerId);
            assertThat(result.customer().name()).isEqualTo("Hồ Gia Bảo");
            assertThat(result.customer().email()).isEqualTo("customer@example.com");

            // Shipping Address
            assertThat(result.shippingAddress()).isNotNull();
            assertThat(result.shippingAddress().fullName()).isEqualTo("Hồ Gia Bảo");
            assertThat(result.shippingAddress().phoneNumber()).isEqualTo("+84901234567");
            assertThat(result.shippingAddress().streetAddress()).isEqualTo("123 Nguyễn Huệ");
            assertThat(result.shippingAddress().ward()).isEqualTo("Phường Bến Nghé");
            assertThat(result.shippingAddress().state()).isEqualTo("Quận 1");
            assertThat(result.shippingAddress().city()).isEqualTo("TP.HCM");
            assertThat(result.shippingAddress().zipCode()).isEqualTo("70000");

            // Items
            assertThat(result.items()).hasSize(1);
            assertThat(result.items().get(0).productName()).isEqualTo("Wireless Bluetooth Headphones");
            assertThat(result.items().get(0).productImage()).isEqualTo("https://cdn.example.com/products/headphones.jpg");
            assertThat(result.items().get(0).quantity()).isEqualTo(2);
            assertThat(result.items().get(0).subtotal()).isEqualByComparingTo("5000000");
        }
    }

    @Nested
    @DisplayName("Update Order Status For Admin Tests")
    class UpdateOrderStatusForAdmin {

        @Test
        @DisplayName("Should throw AppException when order id is invalid format")
        void shouldThrowAppException_whenOrderIdIsInvalidFormat() {
            // Arrange
            UpdateOrderStatusRequest request = new UpdateOrderStatusRequest(OrderStatus.SHIPPED);

            // Act & Assert
            assertThatThrownBy(() -> orderService.updateOrderStatusForAdmin("invalid-uuid", request))
                    .isInstanceOf(AppException.class)
                    .extracting("errorCode")
                    .isEqualTo(ErrorCode.ORDER_NOT_FOUND);

            verify(orderRepository, never()).findWithUserById(any());
        }

        @Test
        @DisplayName("Should throw AppException when order does not exist")
        void shouldThrowAppException_whenOrderDoesNotExist() {
            // Arrange
            UUID orderId = UUID.randomUUID();
            UpdateOrderStatusRequest request = new UpdateOrderStatusRequest(OrderStatus.SHIPPED);
            when(orderRepository.findWithUserById(orderId)).thenReturn(Optional.empty());

            // Act & Assert
            assertThatThrownBy(() -> orderService.updateOrderStatusForAdmin(orderId.toString(), request))
                    .isInstanceOf(AppException.class)
                    .extracting("errorCode")
                    .isEqualTo(ErrorCode.ORDER_NOT_FOUND);

            verify(orderRepository, never()).save(any());
        }

        @Test
        @DisplayName("Should throw AppException when target status is same as current status")
        void shouldThrowAppException_whenTargetStatusIsSameAsCurrent() {
            // Arrange
            UUID orderId = UUID.randomUUID();
            Order order = Order.builder().id(orderId).status(OrderStatus.CONFIRMED).build();
            UpdateOrderStatusRequest request = new UpdateOrderStatusRequest(OrderStatus.CONFIRMED);
            when(orderRepository.findWithUserById(orderId)).thenReturn(Optional.of(order));

            // Act & Assert
            assertThatThrownBy(() -> orderService.updateOrderStatusForAdmin(orderId.toString(), request))
                    .isInstanceOf(AppException.class)
                    .extracting("errorCode")
                    .isEqualTo(ErrorCode.ORDER_STATUS_INVALID);

            verify(orderRepository, never()).save(any());
        }

        @Test
        @DisplayName("Should throw AppException when transition is backward")
        void shouldThrowAppException_whenTransitionIsBackward() {
            // Arrange
            UUID orderId = UUID.randomUUID();
            Order order = Order.builder().id(orderId).status(OrderStatus.SHIPPED).build();
            UpdateOrderStatusRequest request = new UpdateOrderStatusRequest(OrderStatus.CONFIRMED);
            when(orderRepository.findWithUserById(orderId)).thenReturn(Optional.of(order));

            // Act & Assert
            assertThatThrownBy(() -> orderService.updateOrderStatusForAdmin(orderId.toString(), request))
                    .isInstanceOf(AppException.class)
                    .extracting("errorCode")
                    .isEqualTo(ErrorCode.ORDER_STATUS_INVALID);

            verify(orderRepository, never()).save(any());
        }

        @Test
        @DisplayName("Should throw AppException when transition jumps forward")
        void shouldThrowAppException_whenTransitionJumpsForward() {
            // Arrange
            UUID orderId = UUID.randomUUID();
            Order order = Order.builder().id(orderId).status(OrderStatus.CONFIRMED).build();
            UpdateOrderStatusRequest request = new UpdateOrderStatusRequest(OrderStatus.DELIVERED);
            when(orderRepository.findWithUserById(orderId)).thenReturn(Optional.of(order));

            // Act & Assert
            assertThatThrownBy(() -> orderService.updateOrderStatusForAdmin(orderId.toString(), request))
                    .isInstanceOf(AppException.class)
                    .extracting("errorCode")
                    .isEqualTo(ErrorCode.ORDER_STATUS_INVALID);

            verify(orderRepository, never()).save(any());
        }

        @Test
        @DisplayName("Should throw AppException when order is in terminal state DELIVERED")
        void shouldThrowAppException_whenOrderIsDelivered() {
            // Arrange
            UUID orderId = UUID.randomUUID();
            Order order = Order.builder().id(orderId).status(OrderStatus.DELIVERED).build();
            UpdateOrderStatusRequest request = new UpdateOrderStatusRequest(OrderStatus.CANCELLED);
            when(orderRepository.findWithUserById(orderId)).thenReturn(Optional.of(order));

            // Act & Assert
            assertThatThrownBy(() -> orderService.updateOrderStatusForAdmin(orderId.toString(), request))
                    .isInstanceOf(AppException.class)
                    .extracting("errorCode")
                    .isEqualTo(ErrorCode.ORDER_STATUS_INVALID);

            verify(orderRepository, never()).save(any());
        }

        @Test
        @DisplayName("Should throw AppException when order is in terminal state CANCELLED")
        void shouldThrowAppException_whenOrderIsCancelled() {
            // Arrange
            UUID orderId = UUID.randomUUID();
            Order order = Order.builder().id(orderId).status(OrderStatus.CANCELLED).build();
            UpdateOrderStatusRequest request = new UpdateOrderStatusRequest(OrderStatus.CONFIRMED);
            when(orderRepository.findWithUserById(orderId)).thenReturn(Optional.of(order));

            // Act & Assert
            assertThatThrownBy(() -> orderService.updateOrderStatusForAdmin(orderId.toString(), request))
                    .isInstanceOf(AppException.class)
                    .extracting("errorCode")
                    .isEqualTo(ErrorCode.ORDER_STATUS_INVALID);

            verify(orderRepository, never()).save(any());
        }

        @Test
        @DisplayName("Should transition from PENDING to CONFIRMED and set confirmedAt if null")
        void shouldTransitionFromPendingToConfirmedSuccessfully() {
            // Arrange
            UUID orderId = UUID.randomUUID();
            User user = User.builder().id(UUID.randomUUID()).name("User A").email("a@example.com").build();
            Order order = Order.builder()
                    .id(orderId)
                    .user(user)
                    .status(OrderStatus.PENDING)
                    .confirmedAt(null)
                    .build();
            UpdateOrderStatusRequest request = new UpdateOrderStatusRequest(OrderStatus.CONFIRMED);

            when(orderRepository.findWithUserById(orderId)).thenReturn(Optional.of(order));
            when(orderItemRepository.findByOrderIdOrderByIdAsc(orderId)).thenReturn(List.of());
            when(orderRepository.save(order)).thenReturn(order);

            // Act
            AdminOrderDetailResponse result = orderService.updateOrderStatusForAdmin(orderId.toString(), request);

            // Assert
            assertThat(result.status()).isEqualTo(OrderStatus.CONFIRMED);
            assertThat(order.getStatus()).isEqualTo(OrderStatus.CONFIRMED);
            assertThat(order.getConfirmedAt()).isNotNull();
            verify(productService, never()).restoreStock(any(), anyInt());
            verify(orderRepository).save(order);
        }

        @Test
        @DisplayName("Should transition from CONFIRMED to SHIPPED and set shippedAt")
        void shouldTransitionFromConfirmedToShippedSuccessfully() {
            // Arrange
            UUID orderId = UUID.randomUUID();
            User user = User.builder().id(UUID.randomUUID()).name("User A").email("a@example.com").build();
            Order order = Order.builder()
                    .id(orderId)
                    .user(user)
                    .status(OrderStatus.CONFIRMED)
                    .build();
            UpdateOrderStatusRequest request = new UpdateOrderStatusRequest(OrderStatus.SHIPPED);

            when(orderRepository.findWithUserById(orderId)).thenReturn(Optional.of(order));
            when(orderItemRepository.findByOrderIdOrderByIdAsc(orderId)).thenReturn(List.of());
            when(orderRepository.save(order)).thenReturn(order);

            // Act
            AdminOrderDetailResponse result = orderService.updateOrderStatusForAdmin(orderId.toString(), request);

            // Assert
            assertThat(result.status()).isEqualTo(OrderStatus.SHIPPED);
            assertThat(order.getStatus()).isEqualTo(OrderStatus.SHIPPED);
            assertThat(order.getShippedAt()).isNotNull();
            verify(productService, never()).restoreStock(any(), anyInt());
            verify(orderRepository).save(order);
        }

        @Test
        @DisplayName("Should transition from SHIPPED to DELIVERED and set deliveredAt")
        void shouldTransitionFromShippedToDeliveredSuccessfully() {
            // Arrange
            UUID orderId = UUID.randomUUID();
            User user = User.builder().id(UUID.randomUUID()).name("User A").email("a@example.com").build();
            Order order = Order.builder()
                    .id(orderId)
                    .user(user)
                    .status(OrderStatus.SHIPPED)
                    .build();
            UpdateOrderStatusRequest request = new UpdateOrderStatusRequest(OrderStatus.DELIVERED);

            when(orderRepository.findWithUserById(orderId)).thenReturn(Optional.of(order));
            when(orderItemRepository.findByOrderIdOrderByIdAsc(orderId)).thenReturn(List.of());
            when(orderRepository.save(order)).thenReturn(order);

            // Act
            AdminOrderDetailResponse result = orderService.updateOrderStatusForAdmin(orderId.toString(), request);

            // Assert
            assertThat(result.status()).isEqualTo(OrderStatus.DELIVERED);
            assertThat(order.getStatus()).isEqualTo(OrderStatus.DELIVERED);
            assertThat(order.getDeliveredAt()).isNotNull();
            verify(productService, never()).restoreStock(any(), anyInt());
            verify(orderRepository).save(order);
        }

        @Test
        @DisplayName("Should transition to CANCELLED and restore stock in productId order when current is CONFIRMED")
        void shouldTransitionToCancelledAndRestoreStockSuccessfully() {
            // Arrange
            UUID orderId = UUID.randomUUID();
            UUID prod1Id = UUID.fromString("0194a000-0000-7000-8000-000000000002");
            UUID prod2Id = UUID.fromString("0194a000-0000-7000-8000-000000000001");

            Product prod1 = Product.builder().id(prod1Id).build();
            Product prod2 = Product.builder().id(prod2Id).build();

            OrderItem item1 = OrderItem.builder().id(UUID.randomUUID()).product(prod1).quantity(3).build();
            OrderItem item2 = OrderItem.builder().id(UUID.randomUUID()).product(prod2).quantity(1).build();

            User user = User.builder().id(UUID.randomUUID()).name("User A").email("a@example.com").build();
            Order order = Order.builder()
                    .id(orderId)
                    .user(user)
                    .status(OrderStatus.CONFIRMED)
                    .build();
            UpdateOrderStatusRequest request = new UpdateOrderStatusRequest(OrderStatus.CANCELLED);

            when(orderRepository.findWithUserById(orderId)).thenReturn(Optional.of(order));
            when(orderItemRepository.findByOrderIdOrderByIdAsc(orderId)).thenReturn(List.of(item1, item2));
            when(orderRepository.save(order)).thenReturn(order);

            // Act
            AdminOrderDetailResponse result = orderService.updateOrderStatusForAdmin(orderId.toString(), request);

            // Assert
            assertThat(result.status()).isEqualTo(OrderStatus.CANCELLED);
            assertThat(order.getStatus()).isEqualTo(OrderStatus.CANCELLED);
            assertThat(order.getCancelledAt()).isNotNull();

            // Verify stock restoration in prod2 (ascending) then prod1 order
            var inOrder = inOrder(productService);
            inOrder.verify(productService).restoreStock(prod2Id, 1);
            inOrder.verify(productService).restoreStock(prod1Id, 3);
            verify(orderRepository).save(order);
        }

        @Test
        @DisplayName("Should transition from SHIPPED to CANCELLED and restore stock successfully")
        void shouldTransitionFromShippedToCancelledAndRestoreStockSuccessfully() {
            // Arrange
            UUID orderId = UUID.randomUUID();
            UUID prodId = UUID.randomUUID();
            Product prod = Product.builder().id(prodId).build();
            OrderItem item = OrderItem.builder().id(UUID.randomUUID()).product(prod).quantity(2).build();

            User user = User.builder().id(UUID.randomUUID()).name("User A").email("a@example.com").build();
            Order order = Order.builder()
                    .id(orderId)
                    .user(user)
                    .status(OrderStatus.SHIPPED)
                    .build();
            UpdateOrderStatusRequest request = new UpdateOrderStatusRequest(OrderStatus.CANCELLED);

            when(orderRepository.findWithUserById(orderId)).thenReturn(Optional.of(order));
            when(orderItemRepository.findByOrderIdOrderByIdAsc(orderId)).thenReturn(List.of(item));
            when(orderRepository.save(order)).thenReturn(order);

            // Act
            AdminOrderDetailResponse result = orderService.updateOrderStatusForAdmin(orderId.toString(), request);

            // Assert
            assertThat(result.status()).isEqualTo(OrderStatus.CANCELLED);
            assertThat(order.getStatus()).isEqualTo(OrderStatus.CANCELLED);
            assertThat(order.getCancelledAt()).isNotNull();

            verify(productService).restoreStock(prodId, 2);
            verify(orderRepository).save(order);
        }
    }
}
