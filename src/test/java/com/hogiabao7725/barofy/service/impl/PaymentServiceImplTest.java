package com.hogiabao7725.barofy.service.impl;

import com.hogiabao7725.barofy.config.properties.OrderExpirationProperties;
import com.hogiabao7725.barofy.dto.payment.response.PaymentIntentResponse;
import com.hogiabao7725.barofy.dto.payment.response.PaymentStatusResponse;
import com.hogiabao7725.barofy.entity.Order;
import com.hogiabao7725.barofy.enums.OrderStatus;
import com.hogiabao7725.barofy.enums.PaymentMethod;
import com.hogiabao7725.barofy.enums.PaymentStatus;
import com.hogiabao7725.barofy.exception.AppException;
import com.hogiabao7725.barofy.exception.ErrorCode;
import com.hogiabao7725.barofy.service.OrderService;
import com.stripe.exception.ApiException;
import com.stripe.model.PaymentIntent;
import com.stripe.net.RequestOptions;
import com.stripe.param.PaymentIntentCreateParams;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockedStatic;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

import java.math.BigDecimal;
import java.time.Duration;
import java.time.Instant;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class PaymentServiceImplTest {

    @Mock
    private OrderService orderService;

    @Mock
    private OrderExpirationProperties orderExpirationProperties;

    @InjectMocks
    private PaymentServiceImpl paymentService;

    private UUID userId;
    private UUID orderId;
    private Order order;

    @BeforeEach
    void setUp() {
        userId = UUID.randomUUID();
        orderId = UUID.randomUUID();

        order = Order.builder()
                .id(orderId)
                .orderNumber("ORD-20261018-ABC123")
                .status(OrderStatus.PENDING)
                .paymentMethod(PaymentMethod.STRIPE)
                .paymentStatus(PaymentStatus.PENDING)
                .totalAmount(new BigDecimal("500000"))
                .build();

        lenient().when(orderExpirationProperties.ttl()).thenReturn(Duration.ofMinutes(7));
    }

    @Nested
    @DisplayName("Validation Tests")
    class ValidationTests {

        @Test
        @DisplayName("Should throw ORDER_NOT_FOUND when order does not exist or does not belong to user")
        void shouldThrowExceptionWhenOrderNotFound() {
            when(orderService.getEntityByIdAndUserId(orderId, userId))
                    .thenThrow(new AppException(ErrorCode.ORDER_NOT_FOUND));

            assertThatThrownBy(() -> paymentService.createPaymentIntent(userId, orderId))
                    .isInstanceOf(AppException.class)
                    .satisfies(ex -> {
                        AppException appEx = (AppException) ex;
                        assertThat(appEx.getErrorCode()).isEqualTo(ErrorCode.ORDER_NOT_FOUND);
                    });
        }

        @Test
        @DisplayName("Should throw ORDER_PAYMENT_METHOD_INVALID when order payment method is not STRIPE")
        void shouldThrowExceptionWhenPaymentMethodNotStripe() {
            order.setPaymentMethod(PaymentMethod.COD);
            when(orderService.getEntityByIdAndUserId(orderId, userId)).thenReturn(order);

            assertThatThrownBy(() -> paymentService.createPaymentIntent(userId, orderId))
                    .isInstanceOf(AppException.class)
                    .satisfies(ex -> {
                        AppException appEx = (AppException) ex;
                        assertThat(appEx.getErrorCode()).isEqualTo(ErrorCode.ORDER_PAYMENT_METHOD_INVALID);
                    });
        }

        @Test
        @DisplayName("Should throw ORDER_ALREADY_PAID when order payment status is PAID")
        void shouldThrowExceptionWhenOrderAlreadyPaid() {
            order.setPaymentStatus(PaymentStatus.PAID);
            when(orderService.getEntityByIdAndUserId(orderId, userId)).thenReturn(order);

            assertThatThrownBy(() -> paymentService.createPaymentIntent(userId, orderId))
                    .isInstanceOf(AppException.class)
                    .satisfies(ex -> {
                        AppException appEx = (AppException) ex;
                        assertThat(appEx.getErrorCode()).isEqualTo(ErrorCode.ORDER_ALREADY_PAID);
                    });
        }

        @Test
        @DisplayName("Should throw ORDER_ALREADY_PAID when order status is CONFIRMED")
        void shouldThrowExceptionWhenOrderStatusIsConfirmed() {
            order.setStatus(OrderStatus.CONFIRMED);
            when(orderService.getEntityByIdAndUserId(orderId, userId)).thenReturn(order);

            assertThatThrownBy(() -> paymentService.createPaymentIntent(userId, orderId))
                    .isInstanceOf(AppException.class)
                    .satisfies(ex -> {
                        AppException appEx = (AppException) ex;
                        assertThat(appEx.getErrorCode()).isEqualTo(ErrorCode.ORDER_ALREADY_PAID);
                    });
        }

        @Test
        @DisplayName("Should throw ORDER_ALREADY_CANCELLED when order status is CANCELLED")
        void shouldThrowExceptionWhenOrderIsCancelled() {
            order.setStatus(OrderStatus.CANCELLED);
            when(orderService.getEntityByIdAndUserId(orderId, userId)).thenReturn(order);

            assertThatThrownBy(() -> paymentService.createPaymentIntent(userId, orderId))
                    .isInstanceOf(AppException.class)
                    .satisfies(ex -> {
                        AppException appEx = (AppException) ex;
                        assertThat(appEx.getErrorCode()).isEqualTo(ErrorCode.ORDER_ALREADY_CANCELLED);
                    });
        }

        @Test
        @DisplayName("Should throw ORDER_PAYMENT_EXPIRED when order has exceeded expiration window")
        void shouldThrowExceptionWhenOrderIsExpired() {
            ReflectionTestUtils.setField(order, "createdAt", Instant.now().minus(Duration.ofMinutes(7)).minusSeconds(1));
            when(orderService.getEntityByIdAndUserId(orderId, userId)).thenReturn(order);

            assertThatThrownBy(() -> paymentService.createPaymentIntent(userId, orderId))
                    .isInstanceOf(AppException.class)
                    .satisfies(ex -> {
                        AppException appEx = (AppException) ex;
                        assertThat(appEx.getErrorCode()).isEqualTo(ErrorCode.ORDER_PAYMENT_EXPIRED);
                    });
        }
    }

    @Nested
    @DisplayName("PaymentIntent Creation & Reuse Tests")
    class PaymentIntentTests {

        @Test
        @DisplayName("Should create new PaymentIntent when order has no previous intent")
        void shouldCreateNewPaymentIntentSuccessfully() {
            when(orderService.getEntityByIdAndUserId(orderId, userId)).thenReturn(order);

            PaymentIntent mockIntent = mock(PaymentIntent.class);
            when(mockIntent.getId()).thenReturn("pi_test_123");
            when(mockIntent.getClientSecret()).thenReturn("pi_test_123_secret_abc");

            try (MockedStatic<PaymentIntent> mockedStatic = mockStatic(PaymentIntent.class)) {
                mockedStatic.when(() -> PaymentIntent.create(any(PaymentIntentCreateParams.class), any(RequestOptions.class)))
                        .thenReturn(mockIntent);

                PaymentIntentResponse response = paymentService.createPaymentIntent(userId, orderId);

                assertThat(response).isNotNull();
                assertThat(response.clientSecret()).isEqualTo("pi_test_123_secret_abc");

                verify(orderService).save(order);
                assertThat(order.getPaymentIntentId()).isEqualTo("pi_test_123");
            }
        }

        @Test
        @DisplayName("Should reuse existing PaymentIntent when status is requires_payment_method and amount matches")
        void shouldReuseExistingPaymentIntent() {
            order.setPaymentIntentId("pi_existing_999");
            when(orderService.getEntityByIdAndUserId(orderId, userId)).thenReturn(order);

            PaymentIntent existingMock = mock(PaymentIntent.class);
            when(existingMock.getId()).thenReturn("pi_existing_999");
            when(existingMock.getClientSecret()).thenReturn("pi_existing_999_secret_xyz");
            when(existingMock.getStatus()).thenReturn("requires_payment_method");
            when(existingMock.getAmount()).thenReturn(500000L);

            try (MockedStatic<PaymentIntent> mockedStatic = mockStatic(PaymentIntent.class)) {
                mockedStatic.when(() -> PaymentIntent.retrieve("pi_existing_999"))
                        .thenReturn(existingMock);

                PaymentIntentResponse response = paymentService.createPaymentIntent(userId, orderId);

                assertThat(response).isNotNull();
                assertThat(response.clientSecret()).isEqualTo("pi_existing_999_secret_xyz");

                mockedStatic.verify(() -> PaymentIntent.create(any(PaymentIntentCreateParams.class), any(RequestOptions.class)), never());
                verify(orderService, never()).save(any());
            }
        }

        @Test
        @DisplayName("Should return existing PaymentIntent when status is processing")
        void shouldReturnExistingPaymentIntentWhenProcessing() {
            order.setPaymentIntentId("pi_processing_888");
            when(orderService.getEntityByIdAndUserId(orderId, userId)).thenReturn(order);

            PaymentIntent existingMock = mock(PaymentIntent.class);
            when(existingMock.getId()).thenReturn("pi_processing_888");
            when(existingMock.getClientSecret()).thenReturn("pi_processing_888_secret");
            when(existingMock.getStatus()).thenReturn("processing");

            try (MockedStatic<PaymentIntent> mockedStatic = mockStatic(PaymentIntent.class)) {
                mockedStatic.when(() -> PaymentIntent.retrieve("pi_processing_888"))
                        .thenReturn(existingMock);

                PaymentIntentResponse response = paymentService.createPaymentIntent(userId, orderId);

                assertThat(response).isNotNull();
                assertThat(response.clientSecret()).isEqualTo("pi_processing_888_secret");

                mockedStatic.verify(() -> PaymentIntent.create(any(PaymentIntentCreateParams.class), any(RequestOptions.class)), never());
                verify(orderService, never()).save(any());
            }
        }

        @Test
        @DisplayName("Should throw ORDER_ALREADY_PAID when existing PaymentIntent has status succeeded")
        void shouldThrowExceptionWhenExistingPaymentIntentAlreadySucceeded() {
            order.setPaymentIntentId("pi_succeeded_777");
            when(orderService.getEntityByIdAndUserId(orderId, userId)).thenReturn(order);

            PaymentIntent existingMock = mock(PaymentIntent.class);
            when(existingMock.getStatus()).thenReturn("succeeded");

            try (MockedStatic<PaymentIntent> mockedStatic = mockStatic(PaymentIntent.class)) {
                mockedStatic.when(() -> PaymentIntent.retrieve("pi_succeeded_777"))
                        .thenReturn(existingMock);

                assertThatThrownBy(() -> paymentService.createPaymentIntent(userId, orderId))
                        .isInstanceOf(AppException.class)
                        .satisfies(ex -> {
                            AppException appEx = (AppException) ex;
                            assertThat(appEx.getErrorCode()).isEqualTo(ErrorCode.ORDER_ALREADY_PAID);
                        });

                mockedStatic.verify(() -> PaymentIntent.create(any(PaymentIntentCreateParams.class), any(RequestOptions.class)), never());
            }
        }

        @Test
        @DisplayName("Should create new PaymentIntent when existing intent amount does not match")
        void shouldCreateNewPaymentIntentWhenAmountDiffers() {
            order.setPaymentIntentId("pi_existing_999");
            when(orderService.getEntityByIdAndUserId(orderId, userId)).thenReturn(order);

            PaymentIntent existingMock = mock(PaymentIntent.class);
            when(existingMock.getStatus()).thenReturn("requires_payment_method");
            when(existingMock.getAmount()).thenReturn(300000L); // Different from order total 500000L

            PaymentIntent newMock = mock(PaymentIntent.class);
            when(newMock.getId()).thenReturn("pi_new_999");
            when(newMock.getClientSecret()).thenReturn("pi_new_secret");

            try (MockedStatic<PaymentIntent> mockedStatic = mockStatic(PaymentIntent.class)) {
                mockedStatic.when(() -> PaymentIntent.retrieve("pi_existing_999"))
                        .thenReturn(existingMock);
                mockedStatic.when(() -> PaymentIntent.create(any(PaymentIntentCreateParams.class), any(RequestOptions.class)))
                        .thenReturn(newMock);

                PaymentIntentResponse response = paymentService.createPaymentIntent(userId, orderId);

                assertThat(response.clientSecret()).isEqualTo("pi_new_secret");
                verify(orderService).save(order);
                assertThat(order.getPaymentIntentId()).isEqualTo("pi_new_999");
            }
        }

        @Test
        @DisplayName("Should fallback to creating new PaymentIntent when retrieve throws StripeException")
        void shouldFallbackWhenRetrieveFails() {
            order.setPaymentIntentId("pi_stale_111");
            when(orderService.getEntityByIdAndUserId(orderId, userId)).thenReturn(order);

            PaymentIntent newMock = mock(PaymentIntent.class);
            when(newMock.getId()).thenReturn("pi_new_222");
            when(newMock.getClientSecret()).thenReturn("pi_new_222_secret_new");

            try (MockedStatic<PaymentIntent> mockedStatic = mockStatic(PaymentIntent.class)) {
                mockedStatic.when(() -> PaymentIntent.retrieve("pi_stale_111"))
                        .thenThrow(new ApiException("No such payment_intent", null, null, 404, null));

                mockedStatic.when(() -> PaymentIntent.create(any(PaymentIntentCreateParams.class), any(RequestOptions.class)))
                        .thenReturn(newMock);

                PaymentIntentResponse response = paymentService.createPaymentIntent(userId, orderId);

                assertThat(response.clientSecret()).isEqualTo("pi_new_222_secret_new");

                verify(orderService).save(order);
                assertThat(order.getPaymentIntentId()).isEqualTo("pi_new_222");
            }
        }

        @Test
        @DisplayName("Should throw PAYMENT_INTENT_CREATION_FAILED when Stripe create API fails")
        void shouldThrowExceptionWhenStripeApiFails() {
            when(orderService.getEntityByIdAndUserId(orderId, userId)).thenReturn(order);

            try (MockedStatic<PaymentIntent> mockedStatic = mockStatic(PaymentIntent.class)) {
                mockedStatic.when(() -> PaymentIntent.create(any(PaymentIntentCreateParams.class), any(RequestOptions.class)))
                        .thenThrow(new ApiException("Stripe server error", null, null, 500, null));

                assertThatThrownBy(() -> paymentService.createPaymentIntent(userId, orderId))
                        .isInstanceOf(AppException.class)
                        .satisfies(ex -> {
                            AppException appEx = (AppException) ex;
                            assertThat(appEx.getErrorCode()).isEqualTo(ErrorCode.PAYMENT_INTENT_CREATION_FAILED);
                        });
            }
        }
    }

    @Nested
    @DisplayName("getPaymentStatus() Tests")
    class GetPaymentStatusTests {

        @Test
        @DisplayName("Should return status, paymentStatus, and isPaid false when order is PENDING")
        void shouldReturnPendingStatus() {
            when(orderService.getEntityByIdAndUserId(orderId, userId)).thenReturn(order);

            PaymentStatusResponse response = paymentService.getPaymentStatus(userId, orderId);

            assertThat(response).isNotNull();
            assertThat(response.status()).isEqualTo(OrderStatus.PENDING);
            assertThat(response.paymentStatus()).isEqualTo(PaymentStatus.PENDING);
            assertThat(response.isPaid()).isFalse();

            verify(orderService).getEntityByIdAndUserId(orderId, userId);
        }

        @Test
        @DisplayName("Should return CONFIRMED, PAID, and isPaid true when order is paid")
        void shouldReturnConfirmedAndPaidStatus() {
            order.confirmPayment();
            when(orderService.getEntityByIdAndUserId(orderId, userId)).thenReturn(order);

            PaymentStatusResponse response = paymentService.getPaymentStatus(userId, orderId);

            assertThat(response).isNotNull();
            assertThat(response.status()).isEqualTo(OrderStatus.CONFIRMED);
            assertThat(response.paymentStatus()).isEqualTo(PaymentStatus.PAID);
            assertThat(response.isPaid()).isTrue();

            verify(orderService).getEntityByIdAndUserId(orderId, userId);
        }

        @Test
        @DisplayName("Should return PENDING, FAILED, and isPaid false when payment attempt failed")
        void shouldReturnFailedStatus() {
            order.failPayment();
            when(orderService.getEntityByIdAndUserId(orderId, userId)).thenReturn(order);

            PaymentStatusResponse response = paymentService.getPaymentStatus(userId, orderId);

            assertThat(response).isNotNull();
            assertThat(response.status()).isEqualTo(OrderStatus.PENDING);
            assertThat(response.paymentStatus()).isEqualTo(PaymentStatus.FAILED);
            assertThat(response.isPaid()).isFalse();

            verify(orderService).getEntityByIdAndUserId(orderId, userId);
        }

        @Test
        @DisplayName("Should propagate AppException when order is not found or does not belong to user")
        void shouldPropagateExceptionWhenOrderNotFound() {
            when(orderService.getEntityByIdAndUserId(orderId, userId))
                    .thenThrow(new AppException(ErrorCode.ORDER_NOT_FOUND));

            assertThatThrownBy(() -> paymentService.getPaymentStatus(userId, orderId))
                    .isInstanceOf(AppException.class)
                    .extracting("errorCode")
                    .isEqualTo(ErrorCode.ORDER_NOT_FOUND);

            verify(orderService).getEntityByIdAndUserId(orderId, userId);
        }
    }
}
