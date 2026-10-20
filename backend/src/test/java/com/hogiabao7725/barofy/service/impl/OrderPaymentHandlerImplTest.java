package com.hogiabao7725.barofy.service.impl;

import com.hogiabao7725.barofy.entity.Order;
import com.hogiabao7725.barofy.entity.OrderItem;
import com.hogiabao7725.barofy.entity.Product;
import com.hogiabao7725.barofy.enums.OrderStatus;
import com.hogiabao7725.barofy.enums.PaymentStatus;
import com.hogiabao7725.barofy.repository.OrderItemRepository;
import com.hogiabao7725.barofy.repository.OrderRepository;
import com.hogiabao7725.barofy.service.ProductService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InOrder;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.inOrder;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class OrderPaymentHandlerImplTest {

    @Mock
    private OrderRepository orderRepository;

    @Mock
    private OrderItemRepository orderItemRepository;

    @Mock
    private ProductService productService;

    @InjectMocks
    private OrderPaymentHandlerImpl orderPaymentHandler;

    @Nested
    @DisplayName("onPaymentSuccess()")
    class OnPaymentSuccessTests {

        @Test
        @DisplayName("Should successfully fulfill payment: update paymentStatus to PAID and transition status to CONFIRMED")
        void shouldFulfillPaymentSuccessfully() {
            UUID orderId = UUID.randomUUID();
            Order order = Order.builder()
                    .id(orderId)
                    .status(OrderStatus.PENDING)
                    .paymentStatus(PaymentStatus.PENDING)
                    .build();

            when(orderRepository.findById(orderId)).thenReturn(Optional.of(order));

            orderPaymentHandler.onPaymentSuccess(orderId);

            assertThat(order.getPaymentStatus()).isEqualTo(PaymentStatus.PAID);
            assertThat(order.getStatus()).isEqualTo(OrderStatus.CONFIRMED);
            assertThat(order.getConfirmedAt()).isNotNull();
            verify(orderRepository).save(order);
        }

        @Test
        @DisplayName("Should skip fulfillment when order is already paid (idempotency)")
        void shouldSkipWhenOrderAlreadyPaid() {
            UUID orderId = UUID.randomUUID();
            Order order = Order.builder()
                    .id(orderId)
                    .status(OrderStatus.CONFIRMED)
                    .paymentStatus(PaymentStatus.PAID)
                    .build();

            when(orderRepository.findById(orderId)).thenReturn(Optional.of(order));

            orderPaymentHandler.onPaymentSuccess(orderId);

            verify(orderRepository, never()).save(any());
        }

        @Test
        @DisplayName("Should do nothing when order is not found by id")
        void shouldDoNothingWhenOrderNotFound() {
            UUID orderId = UUID.randomUUID();

            when(orderRepository.findById(orderId)).thenReturn(Optional.empty());

            orderPaymentHandler.onPaymentSuccess(orderId);

            verify(orderRepository, never()).save(any());
        }

        @Test
        @DisplayName("Should record paymentStatus PAID but not transition status when order is already CANCELLED")
        void shouldRecordPaymentWhenOrderIsAlreadyCancelled() {
            UUID orderId = UUID.randomUUID();
            Order order = Order.builder()
                    .id(orderId)
                    .status(OrderStatus.CANCELLED)
                    .paymentStatus(PaymentStatus.PENDING)
                    .build();

            when(orderRepository.findById(orderId)).thenReturn(Optional.of(order));

            orderPaymentHandler.onPaymentSuccess(orderId);

            assertThat(order.getPaymentStatus()).isEqualTo(PaymentStatus.PAID);
            assertThat(order.getStatus()).isEqualTo(OrderStatus.CANCELLED);
            verify(orderRepository).save(order);
        }
    }

    @Nested
    @DisplayName("onPaymentFailure()")
    class OnPaymentFailureTests {

        @Test
        @DisplayName("Should mark paymentStatus as FAILED without changing order status")
        void shouldMarkPaymentStatusFailed() {
            UUID orderId = UUID.randomUUID();
            Order order = Order.builder()
                    .id(orderId)
                    .status(OrderStatus.PENDING)
                    .paymentStatus(PaymentStatus.PENDING)
                    .build();

            when(orderRepository.findById(orderId)).thenReturn(Optional.of(order));

            orderPaymentHandler.onPaymentFailure(orderId, "Card declined");

            assertThat(order.getPaymentStatus()).isEqualTo(PaymentStatus.FAILED);
            assertThat(order.getStatus()).isEqualTo(OrderStatus.PENDING);
            verify(orderRepository).save(order);
        }

        @Test
        @DisplayName("Should skip failure update when order is already PAID")
        void shouldSkipWhenOrderAlreadyPaid() {
            UUID orderId = UUID.randomUUID();
            Order order = Order.builder()
                    .id(orderId)
                    .status(OrderStatus.CONFIRMED)
                    .paymentStatus(PaymentStatus.PAID)
                    .build();

            when(orderRepository.findById(orderId)).thenReturn(Optional.of(order));

            orderPaymentHandler.onPaymentFailure(orderId, "Delayed card error");

            verify(orderRepository, never()).save(any());
        }
    }

    @Nested
    @DisplayName("onPaymentCancelled()")
    class OnPaymentCancelledTests {

        @Test
        @DisplayName("Should cancel order, set paymentStatus CANCELLED, and restore stock in ascending productId order")
        void shouldCancelOrderAndRestoreStock() {
            UUID orderId = UUID.randomUUID();

            Order order = Order.builder()
                    .id(orderId)
                    .status(OrderStatus.PENDING)
                    .paymentStatus(PaymentStatus.PENDING)
                    .build();

            UUID smallerId = UUID.fromString("00000000-0000-0000-0000-000000000001");
            UUID largerId = UUID.fromString("00000000-0000-0000-0000-000000000002");

            Product p1 = Product.builder().id(largerId).build();
            Product p2 = Product.builder().id(smallerId).build();

            OrderItem item1 = OrderItem.builder().id(UUID.randomUUID()).product(p1).quantity(2).build();
            OrderItem item2 = OrderItem.builder().id(UUID.randomUUID()).product(p2).quantity(3).build();

            when(orderRepository.findById(orderId)).thenReturn(Optional.of(order));
            when(orderItemRepository.findByOrderIdOrderByIdAsc(orderId)).thenReturn(List.of(item1, item2));

            orderPaymentHandler.onPaymentCancelled(orderId, "Abandoned");

            InOrder inOrder = inOrder(productService);
            inOrder.verify(productService).restoreStock(smallerId, 3);
            inOrder.verify(productService).restoreStock(largerId, 2);

            assertThat(order.getStatus()).isEqualTo(OrderStatus.CANCELLED);
            assertThat(order.getPaymentStatus()).isEqualTo(PaymentStatus.CANCELLED);
            assertThat(order.getCancelledAt()).isNotNull();
            verify(orderRepository).save(order);
        }

        @Test
        @DisplayName("Should skip cancellation when order is already CANCELLED")
        void shouldSkipWhenAlreadyCancelled() {
            UUID orderId = UUID.randomUUID();
            Order order = Order.builder()
                    .id(orderId)
                    .status(OrderStatus.CANCELLED)
                    .paymentStatus(PaymentStatus.CANCELLED)
                    .build();

            when(orderRepository.findById(orderId)).thenReturn(Optional.of(order));

            orderPaymentHandler.onPaymentCancelled(orderId, "Abandoned");

            verify(orderItemRepository, never()).findByOrderIdOrderByIdAsc(any());
            verify(orderRepository, never()).save(any());
        }
    }

    @Nested
    @DisplayName("onChargeRefunded()")
    class OnChargeRefundedTests {

        @Test
        @DisplayName("Should process refund, restore stock, and transition CONFIRMED order to CANCELLED")
        void shouldRefundAndCancelConfirmedOrder() {
            String paymentIntentId = "pi_refund_123";
            UUID orderId = UUID.randomUUID();
            Order order = Order.builder()
                    .id(orderId)
                    .status(OrderStatus.CONFIRMED)
                    .paymentStatus(PaymentStatus.PAID)
                    .paymentIntentId(paymentIntentId)
                    .build();

            UUID productId = UUID.randomUUID();
            Product product = Product.builder().id(productId).build();
            OrderItem item = OrderItem.builder().id(UUID.randomUUID()).product(product).quantity(1).build();

            when(orderRepository.findByPaymentIntentId(paymentIntentId)).thenReturn(Optional.of(order));
            when(orderItemRepository.findByOrderIdOrderByIdAsc(orderId)).thenReturn(List.of(item));

            orderPaymentHandler.onChargeRefunded(paymentIntentId, 500000L);

            assertThat(order.getPaymentStatus()).isEqualTo(PaymentStatus.REFUNDED);
            assertThat(order.getStatus()).isEqualTo(OrderStatus.CANCELLED);
            verify(productService).restoreStock(productId, 1);
            verify(orderRepository).save(order);
        }

        @Test
        @DisplayName("Should update paymentStatus to REFUNDED without modifying order status or restoring stock for DELIVERED order")
        void shouldOnlyRefundPaymentForDeliveredOrder() {
            String paymentIntentId = "pi_refund_delivered";
            UUID orderId = UUID.randomUUID();
            Order order = Order.builder()
                    .id(orderId)
                    .status(OrderStatus.DELIVERED)
                    .paymentStatus(PaymentStatus.PAID)
                    .paymentIntentId(paymentIntentId)
                    .build();

            when(orderRepository.findByPaymentIntentId(paymentIntentId)).thenReturn(Optional.of(order));

            orderPaymentHandler.onChargeRefunded(paymentIntentId, 500000L);

            assertThat(order.getPaymentStatus()).isEqualTo(PaymentStatus.REFUNDED);
            assertThat(order.getStatus()).isEqualTo(OrderStatus.DELIVERED);
            verify(orderItemRepository, never()).findByOrderIdOrderByIdAsc(any());
            verify(orderRepository).save(order);
        }

        @Test
        @DisplayName("Should skip when order is already REFUNDED (idempotency)")
        void shouldSkipWhenAlreadyRefunded() {
            String paymentIntentId = "pi_already_refunded";
            Order order = Order.builder()
                    .status(OrderStatus.CANCELLED)
                    .paymentStatus(PaymentStatus.REFUNDED)
                    .paymentIntentId(paymentIntentId)
                    .build();

            when(orderRepository.findByPaymentIntentId(paymentIntentId)).thenReturn(Optional.of(order));

            orderPaymentHandler.onChargeRefunded(paymentIntentId, 500000L);

            verify(orderRepository, never()).save(any());
        }
    }
}
