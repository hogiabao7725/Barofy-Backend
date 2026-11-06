package com.hogiabao7725.barofy.service.impl;

import com.hogiabao7725.barofy.dto.address.response.AddressResponse;
import com.hogiabao7725.barofy.dto.order.model.OrderStatusCount;
import com.hogiabao7725.barofy.dto.order.request.CreateOrderRequest;
import com.hogiabao7725.barofy.dto.order.request.OrderFilterRequest;
import com.hogiabao7725.barofy.dto.order.response.OrderDetailResponse;
import com.hogiabao7725.barofy.dto.order.response.OrderStatusCountResponse;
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
import com.hogiabao7725.barofy.dto.review.model.OrderReviewCount;
import com.hogiabao7725.barofy.mapper.OrderMapper;
import com.hogiabao7725.barofy.repository.OrderItemRepository;
import com.hogiabao7725.barofy.repository.OrderRepository;
import com.hogiabao7725.barofy.repository.ReviewRepository;
import com.hogiabao7725.barofy.dto.config.model.PricingPolicy;
import com.hogiabao7725.barofy.service.SystemSettingService;
import com.hogiabao7725.barofy.service.AddressService;
import com.hogiabao7725.barofy.service.CartService;
import com.hogiabao7725.barofy.service.ObjectStorageService;
import com.hogiabao7725.barofy.service.OrderPricingCalculator;
import com.hogiabao7725.barofy.service.ProductService;
import com.hogiabao7725.barofy.service.UserService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mapstruct.factory.Mappers;
import org.mockito.ArgumentCaptor;
import org.mockito.InOrder;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Spy;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;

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
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.inOrder;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class OrderServiceImplTest {

    @Mock
    private OrderRepository orderRepository;

    @Mock
    private OrderItemRepository orderItemRepository;

    @Mock
    private ReviewRepository reviewRepository;

    @Mock
    private AddressService addressService;

    @Mock
    private CartService cartService;

    @Mock
    private ProductService productService;

    private final SystemSettingService systemSettingService = mock(SystemSettingService.class);

    @Spy
    private OrderPricingCalculator orderPricingCalculator = new OrderPricingCalculator(systemSettingService);

    @Mock
    private UserService userService;

    @Spy
    private OrderMapper orderMapper = Mappers.getMapper(OrderMapper.class);

    @Mock
    private ObjectStorageService objectStorageService;

    @InjectMocks
    private OrderServiceImpl orderService;

    private UUID userId;
    private UUID addressId;
    private UUID cartItemId;
    private UUID productId;
    private List<UUID> cartItemIds;
    private User sampleUser;
    private AddressResponse sampleAddress;
    private Product sampleProduct;
    private Category sampleCategory;
    private CartItem sampleCartItem;

    @BeforeEach
    void setUp() {
        lenient().when(systemSettingService.getPricingPolicy()).thenReturn(PricingPolicy.DEFAULT);
        userId = UUID.randomUUID();
        addressId = UUID.randomUUID();
        cartItemId = UUID.randomUUID();
        productId = UUID.randomUUID();

        cartItemIds = List.of(cartItemId);

        sampleUser = User.builder()
                .id(userId)
                .email("buyer@example.com")
                .name("Hồ Gia Bảo")
                .build();

        sampleAddress = new AddressResponse(
                addressId,
                "Nhà riêng",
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
                .name("Tai nghe không dây")
                .price(new BigDecimal("2500000"))
                .stock(10)
                .active(true)
                .category(sampleCategory)
                .thumbnailKey("products/headphones.jpg")
                .build();

        sampleCartItem = CartItem.builder()
                .id(cartItemId)
                .product(sampleProduct)
                .quantity(2)
                .build();
    }

    @Nested
    @DisplayName("createOrder() - POST /api/orders")
    class CreateOrderTests {

        @Test
        @DisplayName("Should create order successfully with 7 sections, deduct stock, and purge cart")
        void shouldCreateOrderSuccessfully() {
            // Arrange
            CreateOrderRequest request = new CreateOrderRequest(addressId, PaymentMethod.STRIPE, cartItemIds);

            when(addressService.getAddressById(userId, addressId)).thenReturn(sampleAddress);
            when(cartService.getCartItemsForCheckout(userId, cartItemIds)).thenReturn(List.of(sampleCartItem));
            when(userService.getReferenceById(userId)).thenReturn(sampleUser);
            when(objectStorageService.getPublicUrl("products/headphones.jpg"))
                    .thenReturn("https://cdn.example.com/products/headphones.jpg");

            when(orderRepository.save(any(Order.class))).thenAnswer(invocation -> {
                Order order = invocation.getArgument(0);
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
            assertThat(response.id()).isNotNull();
            assertThat(response.orderNumber()).startsWith("ORD-");
            assertThat(response.status()).isEqualTo(OrderStatus.PENDING);
            assertThat(response.hasReviewed()).isFalse();

            // 1. Shipping Address Section (Snapshot from AddressResponse)
            assertThat(response.shippingAddress()).isNotNull();
            assertThat(response.shippingAddress().fullName()).isEqualTo("Hồ Gia Bảo");
            assertThat(response.shippingAddress().phoneNumber()).isEqualTo("+84901234567");
            assertThat(response.shippingAddress().streetAddress()).isEqualTo("123 Nguyễn Huệ");
            assertThat(response.shippingAddress().ward()).isEqualTo("Phường Bến Nghé");
            assertThat(response.shippingAddress().state()).isEqualTo("Quận 1");
            assertThat(response.shippingAddress().city()).isEqualTo("TP.HCM");
            assertThat(response.shippingAddress().zipCode()).isEqualTo("70000");

            // 2. Pricing Section: 2 * 2.500.000 = 5.000.000đ >= 2.000.000đ (Freeship 0đ, VAT 7% = 350.000đ)
            assertThat(response.pricing()).isNotNull();
            assertThat(response.pricing().subtotalAmount()).isEqualByComparingTo("5000000");
            assertThat(response.pricing().shippingFee()).isEqualByComparingTo("0");
            assertThat(response.pricing().taxAmount()).isEqualByComparingTo("350000");
            assertThat(response.pricing().totalAmount()).isEqualByComparingTo("5350000");

            // 3. Payment Section
            assertThat(response.payment()).isNotNull();
            assertThat(response.payment().method()).isEqualTo(PaymentMethod.STRIPE);
            assertThat(response.payment().status()).isEqualTo(PaymentStatus.PENDING);

            // 4. Timeline Section
            assertThat(response.timeline()).isNotNull();
            assertThat(response.timeline().confirmedAt()).isNull();
            assertThat(response.timeline().shippedAt()).isNull();

            // 5. Items Section
            assertThat(response.items()).hasSize(1);
            assertThat(response.items().getFirst().productId()).isEqualTo(productId);
            assertThat(response.items().getFirst().productName()).isEqualTo("Tai nghe không dây");
            assertThat(response.items().getFirst().price()).isEqualByComparingTo("2500000");
            assertThat(response.items().getFirst().quantity()).isEqualTo(2);
            assertThat(response.items().getFirst().subtotal()).isEqualByComparingTo("5000000");
            assertThat(response.items().getFirst().productImage()).isEqualTo("https://cdn.example.com/products/headphones.jpg");

            // Verifications
            verify(productService).deductStock(productId, 2);
            verify(cartService).removePurchasedItems(userId, cartItemIds);

            ArgumentCaptor<Order> orderCaptor = ArgumentCaptor.forClass(Order.class);
            verify(orderRepository).save(orderCaptor.capture());
            Order capturedOrder = orderCaptor.getValue();
            assertThat(capturedOrder.getStatus()).isEqualTo(OrderStatus.PENDING);
            assertThat(capturedOrder.getConfirmedAt()).isNull();
            assertThat(capturedOrder.getShippingFullName()).isEqualTo("Hồ Gia Bảo");
            assertThat(capturedOrder.getTotalAmount()).isEqualByComparingTo("5350000");
            assertThat(capturedOrder.getTotalItems()).isEqualTo(1);
            assertThat(capturedOrder.getFirstItemName()).isEqualTo("Tai nghe không dây");
            assertThat(capturedOrder.getFirstItemImage()).isEqualTo("products/headphones.jpg");
        }

        @Test
        @DisplayName("Should deduct stock in ascending order of productId to prevent deadlock")
        void shouldDeductStockInAscendingOrderOfProductIdToPreventDeadlock() {
            // Arrange
            UUID smallerId = UUID.fromString("00000000-0000-0000-0000-000000000001");
            UUID largerId = UUID.fromString("00000000-0000-0000-0000-000000000002");

            Product p1 = Product.builder().id(largerId).name("Sản phẩm B").price(new BigDecimal("100000")).stock(10).active(true).build();
            Product p2 = Product.builder().id(smallerId).name("Sản phẩm A").price(new BigDecimal("200000")).stock(10).active(true).build();

            UUID cartItem1Id = UUID.randomUUID();
            UUID cartItem2Id = UUID.randomUUID();

            CartItem item1 = CartItem.builder().id(cartItem1Id).product(p1).quantity(1).build();
            CartItem item2 = CartItem.builder().id(cartItem2Id).product(p2).quantity(2).build();

            List<UUID> cartItemUuids = List.of(cartItem1Id, cartItem2Id);
            CreateOrderRequest request = new CreateOrderRequest(addressId, PaymentMethod.COD, cartItemUuids);

            // Cart service returns list with largerId first
            when(addressService.getAddressById(userId, addressId)).thenReturn(sampleAddress);
            when(cartService.getCartItemsForCheckout(userId, cartItemUuids)).thenReturn(List.of(item1, item2));
            when(userService.getReferenceById(userId)).thenReturn(sampleUser);
            when(orderRepository.save(any(Order.class))).thenAnswer(invocation -> invocation.getArgument(0));

            // Act
            orderService.createOrder(userId, request);

            // Assert: verify stock deduction executed strictly in ascending order (smallerId -> largerId)
            InOrder inOrder = inOrder(productService);
            inOrder.verify(productService).deductStock(smallerId, 2);
            inOrder.verify(productService).deductStock(largerId, 1);
        }

        @Test
        @DisplayName("Should throw AppException when product is inactive")
        void shouldThrowException_whenProductIsInactive() {
            // Arrange
            sampleProduct.setActive(false);
            CreateOrderRequest request = new CreateOrderRequest(addressId, PaymentMethod.STRIPE, cartItemIds);

            when(addressService.getAddressById(userId, addressId)).thenReturn(sampleAddress);
            when(cartService.getCartItemsForCheckout(userId, cartItemIds)).thenReturn(List.of(sampleCartItem));

            // Act & Assert
            assertThatThrownBy(() -> orderService.createOrder(userId, request))
                    .isInstanceOf(AppException.class)
                    .extracting("errorCode")
                    .isEqualTo(ErrorCode.PRODUCT_NOT_AVAILABLE);

            verify(productService, never()).deductStock(any(), anyInt());
            verify(orderRepository, never()).save(any());
        }

        @Test
        @DisplayName("Should throw AppException when product category is inactive")
        void shouldThrowException_whenCategoryIsInactive() {
            // Arrange
            sampleCategory.setActive(false);
            CreateOrderRequest request = new CreateOrderRequest(addressId, PaymentMethod.STRIPE, cartItemIds);

            when(addressService.getAddressById(userId, addressId)).thenReturn(sampleAddress);
            when(cartService.getCartItemsForCheckout(userId, cartItemIds)).thenReturn(List.of(sampleCartItem));

            // Act & Assert
            assertThatThrownBy(() -> orderService.createOrder(userId, request))
                    .isInstanceOf(AppException.class)
                    .extracting("errorCode")
                    .isEqualTo(ErrorCode.PRODUCT_NOT_AVAILABLE);

            verify(productService, never()).deductStock(any(), anyInt());
            verify(orderRepository, never()).save(any());
        }

        @Test
        @DisplayName("Should propagate AppException when product stock is insufficient")
        void shouldPropagateException_whenProductStockIsInsufficient() {
            // Arrange
            CreateOrderRequest request = new CreateOrderRequest(addressId, PaymentMethod.STRIPE, cartItemIds);

            when(addressService.getAddressById(userId, addressId)).thenReturn(sampleAddress);
            when(cartService.getCartItemsForCheckout(userId, cartItemIds)).thenReturn(List.of(sampleCartItem));

            doThrow(new AppException(ErrorCode.INSUFFICIENT_STOCK))
                    .when(productService).deductStock(productId, 2);

            // Act & Assert
            assertThatThrownBy(() -> orderService.createOrder(userId, request))
                    .isInstanceOf(AppException.class)
                    .extracting("errorCode")
                    .isEqualTo(ErrorCode.INSUFFICIENT_STOCK);

            verify(orderRepository, never()).save(any());
            verify(cartService, never()).removePurchasedItems(any(), any());
        }

        @Test
        @DisplayName("Should throw AppException when shipping address does not exist")
        void shouldThrowException_whenAddressNotFound() {
            // Arrange
            CreateOrderRequest request = new CreateOrderRequest(addressId, PaymentMethod.STRIPE, cartItemIds);

            when(addressService.getAddressById(userId, addressId))
                    .thenThrow(new AppException(ErrorCode.ADDRESS_NOT_FOUND));

            // Act & Assert
            assertThatThrownBy(() -> orderService.createOrder(userId, request))
                    .isInstanceOf(AppException.class)
                    .extracting("errorCode")
                    .isEqualTo(ErrorCode.ADDRESS_NOT_FOUND);

            verify(cartService, never()).getCartItemsForCheckout(any(), any());
            verify(productService, never()).deductStock(any(), anyInt());
            verify(orderRepository, never()).save(any());
        }
    }

    @Nested
    @DisplayName("getMyOrders() - GET /api/orders")
    class GetMyOrdersTests {

        @Test
        @DisplayName("Should return empty list when user has no orders")
        void shouldReturnEmptyList_whenUserHasNoOrders() {
            // Arrange
            when(orderRepository.findAll(any(Specification.class), any(Sort.class))).thenReturn(List.of());

            // Act
            List<OrderSummaryResponse> result = orderService.getMyOrders(userId, null);

            // Assert
            assertThat(result).isEmpty();
            verify(orderRepository).findAll(any(Specification.class), any(Sort.class));
            verifyNoInteractions(orderItemRepository);
        }

        @Test
        @DisplayName("Should return order summaries from order snapshot fields without querying order items")
        void shouldReturnOrderSummaries_whenUserHasOrders() {
            // Arrange
            UUID order1Id = UUID.randomUUID();
            UUID order2Id = UUID.randomUUID();

            Order order1 = Order.builder()
                    .id(order1Id)
                    .orderNumber("ORD-20261014-111111")
                    .status(OrderStatus.CONFIRMED)
                    .paymentMethod(PaymentMethod.STRIPE)
                    .paymentStatus(PaymentStatus.PAID)
                    .subtotalAmount(new BigDecimal("1000000"))
                    .shippingFee(new BigDecimal("15000"))
                    .taxAmount(new BigDecimal("70000"))
                    .totalAmount(new BigDecimal("1085000"))
                    .totalItems(2)
                    .firstItemName("Tai nghe Bluetooth")
                    .firstItemImage("products/headphones.jpg")
                    .build();

            Order order2 = Order.builder()
                    .id(order2Id)
                    .orderNumber("ORD-20261014-222222")
                    .status(OrderStatus.DELIVERED)
                    .paymentMethod(PaymentMethod.COD)
                    .paymentStatus(PaymentStatus.PAID)
                    .subtotalAmount(new BigDecimal("500000"))
                    .shippingFee(new BigDecimal("30000"))
                    .taxAmount(new BigDecimal("35000"))
                    .totalAmount(new BigDecimal("565000"))
                    .totalItems(1)
                    .firstItemName("Bàn phím cơ")
                    .firstItemImage("products/keyboard.jpg")
                    .build();

            when(orderRepository.findAll(any(Specification.class), any(Sort.class)))
                    .thenReturn(List.of(order1, order2));
            when(objectStorageService.getPublicUrl("products/headphones.jpg"))
                    .thenReturn("https://cdn.example.com/headphones.jpg");
            when(objectStorageService.getPublicUrl("products/keyboard.jpg"))
                    .thenReturn("https://cdn.example.com/keyboard.jpg");

            // Act
            List<OrderSummaryResponse> result = orderService.getMyOrders(userId, null);

            // Assert
            assertThat(result).hasSize(2);

            // Order 1 assertions
            OrderSummaryResponse summary1 = result.get(0);
            assertThat(summary1.id()).isEqualTo(order1Id);
            assertThat(summary1.orderNumber()).isEqualTo("ORD-20261014-111111");
            assertThat(summary1.status()).isEqualTo(OrderStatus.CONFIRMED);
            assertThat(summary1.hasReviewed()).isFalse();
            assertThat(summary1.itemPreview().totalItems()).isEqualTo(2);
            assertThat(summary1.itemPreview().firstItemName()).isEqualTo("Tai nghe Bluetooth");
            assertThat(summary1.itemPreview().firstItemImage()).isEqualTo("https://cdn.example.com/headphones.jpg");
            assertThat(summary1.pricing().totalAmount()).isEqualByComparingTo("1085000");

            // Order 2 assertions
            OrderSummaryResponse summary2 = result.get(1);
            assertThat(summary2.id()).isEqualTo(order2Id);
            assertThat(summary2.orderNumber()).isEqualTo("ORD-20261014-222222");
            assertThat(summary2.status()).isEqualTo(OrderStatus.DELIVERED);
            assertThat(summary2.hasReviewed()).isFalse();
            assertThat(summary2.itemPreview().totalItems()).isEqualTo(1);
            assertThat(summary2.itemPreview().firstItemName()).isEqualTo("Bàn phím cơ");
            assertThat(summary2.itemPreview().firstItemImage()).isEqualTo("https://cdn.example.com/keyboard.jpg");
            assertThat(summary2.pricing().totalAmount()).isEqualByComparingTo("565000");

            // Assert zero calls to orderItemRepository
            verifyNoInteractions(orderItemRepository);
        }

        @Test
        @DisplayName("Should return hasReviewed true when delivered order has all items reviewed")
        void shouldReturnHasReviewedTrue_whenDeliveredOrderHasAllItemsReviewed() {
            // Arrange
            UUID orderId = UUID.randomUUID();
            Order order = Order.builder()
                    .id(orderId)
                    .orderNumber("ORD-20261014-DELIV")
                    .status(OrderStatus.DELIVERED)
                    .totalAmount(new BigDecimal("500000"))
                    .totalItems(2)
                    .firstItemName("Áo thun")
                    .firstItemImage("products/shirt.jpg")
                    .build();

            OrderReviewCount reviewCount = mock(OrderReviewCount.class);
            when(reviewCount.getOrderId()).thenReturn(orderId);
            when(reviewCount.getReviewCount()).thenReturn(2L);

            when(orderRepository.findAll(any(Specification.class), any(Sort.class))).thenReturn(List.of(order));
            when(reviewRepository.countReviewsByOrderIds(List.of(orderId))).thenReturn(List.of(reviewCount));
            when(objectStorageService.getPublicUrl("products/shirt.jpg")).thenReturn("https://cdn.example.com/shirt.jpg");

            // Act
            List<OrderSummaryResponse> result = orderService.getMyOrders(userId, null);

            // Assert
            assertThat(result).hasSize(1);
            assertThat(result.getFirst().hasReviewed()).isTrue();
            verify(reviewRepository).countReviewsByOrderIds(List.of(orderId));
        }

        @Test
        @DisplayName("Should apply filter request and resolve sorting")
        void shouldApplyFilterRequestAndResolveSorting() {
            // Arrange
            OrderFilterRequest request = new OrderFilterRequest(OrderStatus.CONFIRMED, "updated_at_desc");
            ArgumentCaptor<Sort> sortCaptor = ArgumentCaptor.forClass(Sort.class);

            when(orderRepository.findAll(any(Specification.class), sortCaptor.capture())).thenReturn(List.of());

            // Act
            List<OrderSummaryResponse> result = orderService.getMyOrders(userId, request);

            // Assert
            assertThat(result).isEmpty();
            Sort capturedSort = sortCaptor.getValue();
            assertThat(capturedSort.getOrderFor("updatedAt")).isNotNull();
            assertThat(capturedSort.getOrderFor("updatedAt").isDescending()).isTrue();
        }

        @Test
        @DisplayName("Should resolve other sort options correctly")
        void shouldResolveOtherSortOptions() {
            ArgumentCaptor<Sort> sortCaptor = ArgumentCaptor.forClass(Sort.class);
            when(orderRepository.findAll(any(Specification.class), sortCaptor.capture())).thenReturn(List.of());

            orderService.getMyOrders(userId, new OrderFilterRequest(null, "updated_at_asc"));
            assertThat(sortCaptor.getValue().getOrderFor("updatedAt").isAscending()).isTrue();

            orderService.getMyOrders(userId, new OrderFilterRequest(null, "created_at_asc"));
            assertThat(sortCaptor.getValue().getOrderFor("createdAt").isAscending()).isTrue();

            orderService.getMyOrders(userId, new OrderFilterRequest(null, "unknown_sort"));
            assertThat(sortCaptor.getValue().getOrderFor("createdAt").isDescending()).isTrue();
        }
    }

    @Nested
    @DisplayName("getMyOrderStatusCounts() - GET /api/orders/status-counts")
    class GetMyOrderStatusCountsTests {

        @Test
        @DisplayName("Should return all zero counts when user has no orders")
        void shouldReturnZeroCounts_whenUserHasNoOrders() {
            // Arrange
            when(orderRepository.countOrdersByStatus(userId)).thenReturn(List.of());

            // Act
            OrderStatusCountResponse result = orderService.getMyOrderStatusCounts(userId);

            // Assert
            assertThat(result.all()).isZero();
            assertThat(result.pending()).isZero();
            assertThat(result.confirmed()).isZero();
            assertThat(result.shipped()).isZero();
            assertThat(result.delivered()).isZero();
            assertThat(result.cancelled()).isZero();
            verify(orderRepository).countOrdersByStatus(userId);
        }

        @Test
        @DisplayName("Should return accurate counts and correct total when user has orders")
        void shouldReturnAccurateCounts_whenUserHasOrders() {
            // Arrange
            OrderStatusCount pendingCount = mock(OrderStatusCount.class);
            when(pendingCount.getStatus()).thenReturn(OrderStatus.PENDING);
            when(pendingCount.getCount()).thenReturn(2L);

            OrderStatusCount confirmedCount = mock(OrderStatusCount.class);
            when(confirmedCount.getStatus()).thenReturn(OrderStatus.CONFIRMED);
            when(confirmedCount.getCount()).thenReturn(3L);

            OrderStatusCount deliveredCount = mock(OrderStatusCount.class);
            when(deliveredCount.getStatus()).thenReturn(OrderStatus.DELIVERED);
            when(deliveredCount.getCount()).thenReturn(5L);

            when(orderRepository.countOrdersByStatus(userId))
                    .thenReturn(List.of(pendingCount, confirmedCount, deliveredCount));

            // Act
            OrderStatusCountResponse result = orderService.getMyOrderStatusCounts(userId);

            // Assert
            assertThat(result.all()).isEqualTo(10L);
            assertThat(result.pending()).isEqualTo(2L);
            assertThat(result.confirmed()).isEqualTo(3L);
            assertThat(result.shipped()).isZero();
            assertThat(result.delivered()).isEqualTo(5L);
            assertThat(result.cancelled()).isZero();
            verify(orderRepository).countOrdersByStatus(userId);
        }
    }

    @Nested
    @DisplayName("getOrderDetail() - GET /api/orders/{id}")
    class GetOrderDetailTests {

        @Test
        @DisplayName("Should return order detail successfully when order exists and belongs to user")
        void shouldReturnOrderDetailSuccessfully_whenOrderExistsAndBelongsToUser() {
            // Arrange
            UUID orderId = UUID.randomUUID();
            Order order = Order.builder()
                    .id(orderId)
                    .orderNumber("ORD-20261014-ABCDEF")
                    .status(OrderStatus.CONFIRMED)
                    .paymentMethod(PaymentMethod.STRIPE)
                    .paymentStatus(PaymentStatus.PAID)
                    .confirmedAt(Instant.now())
                    .shippingFullName("Hồ Gia Bảo")
                    .shippingPhoneNumber("+84901234567")
                    .shippingStreetAddress("123 Nguyễn Huệ")
                    .shippingWard("Phường Bến Nghé")
                    .shippingState("Quận 1")
                    .shippingCity("TP.HCM")
                    .shippingZipCode("70000")
                    .subtotalAmount(new BigDecimal("5000000"))
                    .shippingFee(BigDecimal.ZERO)
                    .taxAmount(new BigDecimal("350000"))
                    .totalAmount(new BigDecimal("5350000"))
                    .totalItems(1)
                    .firstItemName("Tai nghe không dây")
                    .firstItemImage("products/headphones.jpg")
                    .build();

            OrderItem item = OrderItem.builder()
                    .id(UUID.randomUUID())
                    .order(order)
                    .product(sampleProduct)
                    .productName("Tai nghe không dây")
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
            OrderDetailResponse response = orderService.getOrderDetail(userId, orderId);

            // Assert
            assertThat(response).isNotNull();
            assertThat(response.id()).isEqualTo(orderId);
            assertThat(response.orderNumber()).isEqualTo("ORD-20261014-ABCDEF");
            assertThat(response.status()).isEqualTo(OrderStatus.CONFIRMED);
            assertThat(response.hasReviewed()).isFalse();

            // Shipping Address Section
            assertThat(response.shippingAddress().fullName()).isEqualTo("Hồ Gia Bảo");
            assertThat(response.shippingAddress().streetAddress()).isEqualTo("123 Nguyễn Huệ");

            // Pricing Section
            assertThat(response.pricing().subtotalAmount()).isEqualByComparingTo("5000000");
            assertThat(response.pricing().shippingFee()).isEqualByComparingTo("0");
            assertThat(response.pricing().taxAmount()).isEqualByComparingTo("350000");
            assertThat(response.pricing().totalAmount()).isEqualByComparingTo("5350000");

            // Payment Section
            assertThat(response.payment().method()).isEqualTo(PaymentMethod.STRIPE);
            assertThat(response.payment().status()).isEqualTo(PaymentStatus.PAID);

            // Items Section
            assertThat(response.items()).hasSize(1);
            assertThat(response.items().getFirst().productName()).isEqualTo("Tai nghe không dây");
            assertThat(response.items().getFirst().quantity()).isEqualTo(2);
            assertThat(response.items().getFirst().subtotal()).isEqualByComparingTo("5000000");
            assertThat(response.items().getFirst().productImage()).isEqualTo("https://cdn.example.com/products/headphones.jpg");
        }

        @Test
        @DisplayName("Should throw AppException when order not found or belongs to another user (IDOR prevention)")
        void shouldThrowException_whenOrderNotFoundOrBelongsToAnotherUser() {
            // Arrange
            UUID orderId = UUID.randomUUID();
            when(orderRepository.findByIdAndUserId(orderId, userId)).thenReturn(Optional.empty());

            // Act & Assert
            assertThatThrownBy(() -> orderService.getOrderDetail(userId, orderId))
                    .isInstanceOf(AppException.class)
                    .extracting("errorCode")
                    .isEqualTo(ErrorCode.ORDER_NOT_FOUND);

            verifyNoInteractions(orderItemRepository);
        }

        @Test
        @DisplayName("Should return hasReviewed true when delivered order has all items reviewed")
        void shouldReturnHasReviewedTrue_whenDeliveredOrderHasAllItemsReviewed() {
            // Arrange
            UUID orderId = UUID.randomUUID();
            Order order = Order.builder()
                    .id(orderId)
                    .orderNumber("ORD-20261014-DELIV")
                    .status(OrderStatus.DELIVERED)
                    .paymentMethod(PaymentMethod.COD)
                    .paymentStatus(PaymentStatus.PAID)
                    .shippingFullName("Hồ Gia Bảo")
                    .shippingPhoneNumber("+84901234567")
                    .shippingStreetAddress("123 Nguyễn Huệ")
                    .shippingWard("Phường Bến Nghé")
                    .shippingState("Quận 1")
                    .shippingCity("TP.HCM")
                    .shippingZipCode("70000")
                    .subtotalAmount(new BigDecimal("100000"))
                    .shippingFee(BigDecimal.ZERO)
                    .taxAmount(BigDecimal.ZERO)
                    .totalAmount(new BigDecimal("100000"))
                    .totalItems(1)
                    .firstItemName("Áo thun")
                    .firstItemImage("products/shirt.jpg")
                    .build();

            OrderItem item = OrderItem.builder()
                    .id(UUID.randomUUID())
                    .order(order)
                    .product(sampleProduct)
                    .productName("Áo thun")
                    .price(new BigDecimal("100000"))
                    .quantity(1)
                    .subtotal(new BigDecimal("100000"))
                    .productImage("products/shirt.jpg")
                    .build();

            when(orderRepository.findByIdAndUserId(orderId, userId)).thenReturn(Optional.of(order));
            when(orderItemRepository.findByOrderIdOrderByIdAsc(orderId)).thenReturn(List.of(item));
            when(objectStorageService.getPublicUrl("products/shirt.jpg")).thenReturn("https://cdn.example.com/shirt.jpg");
            when(reviewRepository.countByOrderId(orderId)).thenReturn(1L);

            // Act
            OrderDetailResponse response = orderService.getOrderDetail(userId, orderId);

            // Assert
            assertThat(response).isNotNull();
            assertThat(response.hasReviewed()).isTrue();
            verify(reviewRepository).countByOrderId(orderId);
        }

        @Test
        @DisplayName("Should return hasReviewed false when delivered order has only partial items reviewed")
        void shouldReturnHasReviewedFalse_whenDeliveredOrderHasPartialReviews() {
            // Arrange
            UUID orderId = UUID.randomUUID();
            Order order = Order.builder()
                    .id(orderId)
                    .orderNumber("ORD-20261014-DELIV")
                    .status(OrderStatus.DELIVERED)
                    .paymentMethod(PaymentMethod.COD)
                    .paymentStatus(PaymentStatus.PAID)
                    .shippingFullName("Hồ Gia Bảo")
                    .shippingPhoneNumber("+84901234567")
                    .shippingStreetAddress("123 Nguyễn Huệ")
                    .shippingWard("Phường Bến Nghé")
                    .shippingState("Quận 1")
                    .shippingCity("TP.HCM")
                    .shippingZipCode("70000")
                    .subtotalAmount(new BigDecimal("200000"))
                    .shippingFee(BigDecimal.ZERO)
                    .taxAmount(BigDecimal.ZERO)
                    .totalAmount(new BigDecimal("200000"))
                    .totalItems(2)
                    .firstItemName("Áo thun")
                    .firstItemImage("products/shirt.jpg")
                    .build();

            OrderItem item = OrderItem.builder()
                    .id(UUID.randomUUID())
                    .order(order)
                    .product(sampleProduct)
                    .productName("Áo thun")
                    .price(new BigDecimal("100000"))
                    .quantity(1)
                    .subtotal(new BigDecimal("100000"))
                    .productImage("products/shirt.jpg")
                    .build();

            when(orderRepository.findByIdAndUserId(orderId, userId)).thenReturn(Optional.of(order));
            when(orderItemRepository.findByOrderIdOrderByIdAsc(orderId)).thenReturn(List.of(item));
            when(objectStorageService.getPublicUrl("products/shirt.jpg")).thenReturn("https://cdn.example.com/shirt.jpg");
            when(reviewRepository.countByOrderId(orderId)).thenReturn(1L);

            // Act
            OrderDetailResponse response = orderService.getOrderDetail(userId, orderId);

            // Assert
            assertThat(response).isNotNull();
            assertThat(response.hasReviewed()).isFalse();
            verify(reviewRepository).countByOrderId(orderId);
        }
    }

    @Nested
    @DisplayName("cancelOrder() - PATCH /api/orders/{id}/cancel")
    class CancelOrderTests {

        @Test
        @DisplayName("Should cancel confirmed order, restore stock in ascending productId order, and return updated detail")
        void shouldCancelConfirmedOrderSuccessfully() {
            // Arrange
            UUID orderId = UUID.randomUUID();
            UUID smallerProductId = UUID.fromString("00000000-0000-0000-0000-000000000001");
            UUID largerProductId = UUID.fromString("00000000-0000-0000-0000-000000000002");

            Product p1 = Product.builder().id(largerProductId).name("Sản phẩm B").price(new BigDecimal("100000")).build();
            Product p2 = Product.builder().id(smallerProductId).name("Sản phẩm A").price(new BigDecimal("200000")).build();

            Order order = Order.builder()
                    .id(orderId)
                    .orderNumber("ORD-20261014-ABCDEF")
                    .status(OrderStatus.CONFIRMED)
                    .paymentMethod(PaymentMethod.STRIPE)
                    .paymentStatus(PaymentStatus.PAID)
                    .confirmedAt(Instant.now().minusSeconds(3600))
                    .subtotalAmount(new BigDecimal("700000"))
                    .shippingFee(new BigDecimal("30000"))
                    .taxAmount(new BigDecimal("49000"))
                    .totalAmount(new BigDecimal("779000"))
                    .shippingFullName("Hồ Gia Bảo")
                    .shippingPhoneNumber("+84901234567")
                    .shippingStreetAddress("123 Nguyễn Huệ")
                    .shippingWard("Phường Bến Nghé")
                    .shippingState("Quận 1")
                    .shippingCity("TP.HCM")
                    .shippingZipCode("70000")
                    .build();

            // Items in reverse order (largerProductId first)
            OrderItem item1 = OrderItem.builder()
                    .id(UUID.randomUUID())
                    .order(order)
                    .product(p1)
                    .productName("Sản phẩm B")
                    .quantity(1)
                    .price(new BigDecimal("100000"))
                    .subtotal(new BigDecimal("100000"))
                    .productImage("products/b.jpg")
                    .build();

            OrderItem item2 = OrderItem.builder()
                    .id(UUID.randomUUID())
                    .order(order)
                    .product(p2)
                    .productName("Sản phẩm A")
                    .quantity(3)
                    .price(new BigDecimal("200000"))
                    .subtotal(new BigDecimal("600000"))
                    .productImage("products/a.jpg")
                    .build();

            when(orderRepository.findByIdAndUserId(orderId, userId)).thenReturn(Optional.of(order));
            when(orderItemRepository.findByOrderIdOrderByIdAsc(orderId)).thenReturn(List.of(item1, item2));
            when(orderRepository.save(any(Order.class))).thenAnswer(invocation -> invocation.getArgument(0));

            // Act
            OrderDetailResponse response = orderService.cancelOrder(userId, orderId);

            // Assert: verify stock restored strictly in ascending order (smallerProductId -> largerProductId)
            InOrder inOrder = inOrder(productService);
            inOrder.verify(productService).restoreStock(smallerProductId, 3);
            inOrder.verify(productService).restoreStock(largerProductId, 1);

            // Verify order state
            assertThat(response).isNotNull();
            assertThat(response.status()).isEqualTo(OrderStatus.CANCELLED);
            assertThat(response.timeline().cancelledAt()).isNotNull();

            ArgumentCaptor<Order> orderCaptor = ArgumentCaptor.forClass(Order.class);
            verify(orderRepository).save(orderCaptor.capture());
            assertThat(orderCaptor.getValue().getStatus()).isEqualTo(OrderStatus.CANCELLED);
            assertThat(orderCaptor.getValue().getCancelledAt()).isNotNull();
        }

        @Test
        @DisplayName("Should throw AppException when order not found")
        void shouldThrowException_whenOrderNotFound() {
            // Arrange
            UUID orderId = UUID.randomUUID();
            when(orderRepository.findByIdAndUserId(orderId, userId)).thenReturn(Optional.empty());

            // Act & Assert
            assertThatThrownBy(() -> orderService.cancelOrder(userId, orderId))
                    .isInstanceOf(AppException.class)
                    .extracting("errorCode")
                    .isEqualTo(ErrorCode.ORDER_NOT_FOUND);

            verify(productService, never()).restoreStock(any(), anyInt());
            verify(orderRepository, never()).save(any());
        }

        @Test
        @DisplayName("Should throw AppException when order is in SHIPPED status and customer cannot cancel")
        void shouldThrowException_whenOrderIsShipped() {
            // Arrange
            UUID orderId = UUID.randomUUID();
            Order order = Order.builder()
                    .id(orderId)
                    .status(OrderStatus.SHIPPED)
                    .build();

            when(orderRepository.findByIdAndUserId(orderId, userId)).thenReturn(Optional.of(order));

            // Act & Assert
            assertThatThrownBy(() -> orderService.cancelOrder(userId, orderId))
                    .isInstanceOf(AppException.class)
                    .extracting("errorCode")
                    .isEqualTo(ErrorCode.ORDER_CANNOT_BE_CANCELLED);

            verify(productService, never()).restoreStock(any(), anyInt());
            verify(orderRepository, never()).save(any());
        }

        @Test
        @DisplayName("Should throw AppException when order is already CANCELLED")
        void shouldThrowException_whenOrderAlreadyCancelled() {
            // Arrange
            UUID orderId = UUID.randomUUID();
            Order order = Order.builder()
                    .id(orderId)
                    .status(OrderStatus.CANCELLED)
                    .build();

            when(orderRepository.findByIdAndUserId(orderId, userId)).thenReturn(Optional.of(order));

            // Act & Assert
            assertThatThrownBy(() -> orderService.cancelOrder(userId, orderId))
                    .isInstanceOf(AppException.class)
                    .extracting("errorCode")
                    .isEqualTo(ErrorCode.ORDER_CANNOT_BE_CANCELLED);

            verify(productService, never()).restoreStock(any(), anyInt());
            verify(orderRepository, never()).save(any());
        }
    }

    @Nested
    @DisplayName("getExpiredPendingOrderIds() and cancelExpiredOrder() - Per-order expiration cleanup")
    class CancelExpiredOrderTests {

        @Test
        @DisplayName("Should return list of expired pending order IDs from repository")
        void shouldReturnExpiredPendingOrderIds() {
            Instant cutoffTime = Instant.now().minusSeconds(420);
            UUID orderId = UUID.randomUUID();
            when(orderRepository.findExpiredOrderIds(OrderStatus.PENDING, cutoffTime))
                    .thenReturn(List.of(orderId));

            List<UUID> result = orderService.getExpiredPendingOrderIds(cutoffTime);

            assertThat(result).hasSize(1).contains(orderId);
            verify(orderRepository).findExpiredOrderIds(OrderStatus.PENDING, cutoffTime);
        }

        @Test
        @DisplayName("Should cancel single expired order and restore stock in ascending productId order")
        void shouldCancelSingleExpiredOrderSuccessfully() {
            // Arrange
            UUID orderId = UUID.randomUUID();
            UUID smallerProductId = UUID.fromString("00000000-0000-0000-0000-000000000001");
            UUID largerProductId = UUID.fromString("00000000-0000-0000-0000-000000000002");

            Product p1 = Product.builder().id(largerProductId).name("Sản phẩm B").price(new BigDecimal("100000")).build();
            Product p2 = Product.builder().id(smallerProductId).name("Sản phẩm A").price(new BigDecimal("200000")).build();

            Order order = Order.builder()
                    .id(orderId)
                    .orderNumber("ORD-1")
                    .status(OrderStatus.PENDING)
                    .paymentStatus(PaymentStatus.PENDING)
                    .build();

            OrderItem item1 = OrderItem.builder().id(UUID.randomUUID()).order(order).product(p1).quantity(2).build();
            OrderItem item2 = OrderItem.builder().id(UUID.randomUUID()).order(order).product(p2).quantity(1).build();

            when(orderRepository.findById(orderId)).thenReturn(Optional.of(order));
            when(orderItemRepository.findByOrderIdOrderByIdAsc(orderId)).thenReturn(List.of(item1, item2));
            when(orderRepository.save(any(Order.class))).thenAnswer(inv -> inv.getArgument(0));

            // Act
            orderService.cancelExpiredOrder(orderId);

            // Assert
            assertThat(order.getStatus()).isEqualTo(OrderStatus.CANCELLED);
            assertThat(order.getPaymentStatus()).isEqualTo(PaymentStatus.CANCELLED);

            // Verify stock restored in ascending productId order
            InOrder inOrder = inOrder(productService);
            inOrder.verify(productService).restoreStock(smallerProductId, 1);
            inOrder.verify(productService).restoreStock(largerProductId, 2);

            verify(orderRepository).save(order);
        }

        @Test
        @DisplayName("Should skip cancellation when order does not exist")
        void shouldSkipWhenOrderNotFound() {
            UUID orderId = UUID.randomUUID();
            when(orderRepository.findById(orderId)).thenReturn(Optional.empty());

            orderService.cancelExpiredOrder(orderId);

            verify(orderItemRepository, never()).findByOrderIdOrderByIdAsc(any());
            verify(productService, never()).restoreStock(any(), anyInt());
            verify(orderRepository, never()).save(any());
        }

        @Test
        @DisplayName("Should skip cancellation when order is already CONFIRMED (not PENDING)")
        void shouldSkipWhenOrderIsNotPending() {
            UUID orderId = UUID.randomUUID();
            Order order = Order.builder()
                    .id(orderId)
                    .status(OrderStatus.CONFIRMED)
                    .paymentStatus(PaymentStatus.PAID)
                    .build();
            when(orderRepository.findById(orderId)).thenReturn(Optional.of(order));

            orderService.cancelExpiredOrder(orderId);

            verify(orderItemRepository, never()).findByOrderIdOrderByIdAsc(any());
            verify(productService, never()).restoreStock(any(), anyInt());
            verify(orderRepository, never()).save(any());
        }
    }
}
