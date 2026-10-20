package com.hogiabao7725.barofy.entity;

import com.hogiabao7725.barofy.enums.OrderStatus;
import com.hogiabao7725.barofy.enums.PaymentStatus;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

import java.time.Instant;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class OrderTest {

    @Nested
    @DisplayName("canTransitionTo()")
    class CanTransitionToTests {

        @Test
        @DisplayName("Should return false when target is null or same as current status")
        void shouldReturnFalseForNullOrSameStatus() {
            Order order = Order.builder().status(OrderStatus.PENDING).build();
            assertThat(order.canTransitionTo(null)).isFalse();
            assertThat(order.canTransitionTo(OrderStatus.PENDING)).isFalse();
        }

        @Test
        @DisplayName("PENDING can transition to CONFIRMED or CANCELLED only")
        void pendingTransitions() {
            Order order = Order.builder().status(OrderStatus.PENDING).build();
            assertThat(order.canTransitionTo(OrderStatus.CONFIRMED)).isTrue();
            assertThat(order.canTransitionTo(OrderStatus.CANCELLED)).isTrue();
            assertThat(order.canTransitionTo(OrderStatus.SHIPPED)).isFalse();
            assertThat(order.canTransitionTo(OrderStatus.DELIVERED)).isFalse();
        }

        @Test
        @DisplayName("CONFIRMED can transition to SHIPPED or CANCELLED only")
        void confirmedTransitions() {
            Order order = Order.builder().status(OrderStatus.CONFIRMED).build();
            assertThat(order.canTransitionTo(OrderStatus.SHIPPED)).isTrue();
            assertThat(order.canTransitionTo(OrderStatus.CANCELLED)).isTrue();
            assertThat(order.canTransitionTo(OrderStatus.PENDING)).isFalse();
            assertThat(order.canTransitionTo(OrderStatus.DELIVERED)).isFalse();
        }

        @Test
        @DisplayName("SHIPPED can transition to DELIVERED or CANCELLED only")
        void shippedTransitions() {
            Order order = Order.builder().status(OrderStatus.SHIPPED).build();
            assertThat(order.canTransitionTo(OrderStatus.DELIVERED)).isTrue();
            assertThat(order.canTransitionTo(OrderStatus.CANCELLED)).isTrue();
            assertThat(order.canTransitionTo(OrderStatus.PENDING)).isFalse();
            assertThat(order.canTransitionTo(OrderStatus.CONFIRMED)).isFalse();
        }

        @ParameterizedTest
        @EnumSource(OrderStatus.class)
        @DisplayName("DELIVERED cannot transition to any status")
        void deliveredTransitions(OrderStatus target) {
            Order order = Order.builder().status(OrderStatus.DELIVERED).build();
            assertThat(order.canTransitionTo(target)).isFalse();
        }

        @ParameterizedTest
        @EnumSource(OrderStatus.class)
        @DisplayName("CANCELLED cannot transition to any status")
        void cancelledTransitions(OrderStatus target) {
            Order order = Order.builder().status(OrderStatus.CANCELLED).build();
            assertThat(order.canTransitionTo(target)).isFalse();
        }
    }

    @Nested
    @DisplayName("transitionTo()")
    class TransitionToTests {

        @Test
        @DisplayName("Should transition from PENDING to CONFIRMED and record confirmedAt")
        void shouldTransitionPendingToConfirmed() {
            Order order = Order.builder().status(OrderStatus.PENDING).build();
            order.transitionTo(OrderStatus.CONFIRMED);

            assertThat(order.getStatus()).isEqualTo(OrderStatus.CONFIRMED);
            assertThat(order.getConfirmedAt()).isNotNull();
        }

        @Test
        @DisplayName("Should preserve existing confirmedAt if already set")
        void shouldPreserveExistingConfirmedAt() {
            Instant existing = Instant.now().minusSeconds(3600);
            Order order = Order.builder().status(OrderStatus.PENDING).confirmedAt(existing).build();
            order.transitionTo(OrderStatus.CONFIRMED);

            assertThat(order.getConfirmedAt()).isEqualTo(existing);
        }

        @Test
        @DisplayName("Should transition from CONFIRMED to SHIPPED and record shippedAt")
        void shouldTransitionConfirmedToShipped() {
            Order order = Order.builder().status(OrderStatus.CONFIRMED).build();
            order.transitionTo(OrderStatus.SHIPPED);

            assertThat(order.getStatus()).isEqualTo(OrderStatus.SHIPPED);
            assertThat(order.getShippedAt()).isNotNull();
        }

        @Test
        @DisplayName("Should transition from SHIPPED to DELIVERED and record deliveredAt")
        void shouldTransitionShippedToDelivered() {
            Order order = Order.builder().status(OrderStatus.SHIPPED).build();
            order.transitionTo(OrderStatus.DELIVERED);

            assertThat(order.getStatus()).isEqualTo(OrderStatus.DELIVERED);
            assertThat(order.getDeliveredAt()).isNotNull();
        }

        @Test
        @DisplayName("Should transition to CANCELLED and record cancelledAt")
        void shouldTransitionToCancelled() {
            Order order = Order.builder().status(OrderStatus.PENDING).build();
            order.transitionTo(OrderStatus.CANCELLED);

            assertThat(order.getStatus()).isEqualTo(OrderStatus.CANCELLED);
            assertThat(order.getCancelledAt()).isNotNull();
        }

        @Test
        @DisplayName("Should throw IllegalStateException on invalid transition")
        void shouldThrowOnInvalidTransition() {
            Order order = Order.builder().status(OrderStatus.PENDING).build();
            assertThatThrownBy(() -> order.transitionTo(OrderStatus.DELIVERED))
                    .isInstanceOf(IllegalStateException.class)
                    .hasMessageContaining("Cannot transition order from PENDING to DELIVERED");
        }
    }

    @Nested
    @DisplayName("canCancelByCustomer()")
    class CanCancelByCustomerTests {

        @Test
        @DisplayName("Customer can cancel PENDING and CONFIRMED orders")
        void customerCanCancelPendingAndConfirmed() {
            Order pendingOrder = Order.builder().status(OrderStatus.PENDING).build();
            Order confirmedOrder = Order.builder().status(OrderStatus.CONFIRMED).build();

            assertThat(pendingOrder.canCancelByCustomer()).isTrue();
            assertThat(confirmedOrder.canCancelByCustomer()).isTrue();
        }

        @Test
        @DisplayName("Customer cannot cancel SHIPPED, DELIVERED, or CANCELLED orders")
        void customerCannotCancelOtherStatuses() {
            Order shippedOrder = Order.builder().status(OrderStatus.SHIPPED).build();
            Order deliveredOrder = Order.builder().status(OrderStatus.DELIVERED).build();
            Order cancelledOrder = Order.builder().status(OrderStatus.CANCELLED).build();

            assertThat(shippedOrder.canCancelByCustomer()).isFalse();
            assertThat(deliveredOrder.canCancelByCustomer()).isFalse();
            assertThat(cancelledOrder.canCancelByCustomer()).isFalse();
        }
    }

    @Nested
    @DisplayName("isPaid()")
    class IsPaidTests {

        @Test
        @DisplayName("Should return true when paymentStatus is PAID")
        void shouldReturnTrueWhenPaymentStatusPaid() {
            Order order = Order.builder()
                    .status(OrderStatus.PENDING)
                    .paymentStatus(PaymentStatus.PAID)
                    .build();
            assertThat(order.isPaid()).isTrue();
        }

        @Test
        @DisplayName("Should return true when status is CONFIRMED")
        void shouldReturnTrueWhenStatusConfirmed() {
            Order order = Order.builder()
                    .status(OrderStatus.CONFIRMED)
                    .paymentStatus(PaymentStatus.PENDING)
                    .build();
            assertThat(order.isPaid()).isTrue();
        }

        @Test
        @DisplayName("Should return false when neither paymentStatus is PAID nor status is CONFIRMED")
        void shouldReturnFalseWhenUnpaid() {
            Order order = Order.builder()
                    .status(OrderStatus.PENDING)
                    .paymentStatus(PaymentStatus.PENDING)
                    .build();
            assertThat(order.isPaid()).isFalse();
        }
    }

    @Nested
    @DisplayName("Domain Action Methods")
    class DomainActionMethodsTests {

        @Test
        @DisplayName("confirmPayment() should set paymentStatus PAID and transition to CONFIRMED when PENDING")
        void confirmPaymentFromPending() {
            Order order = Order.builder()
                    .status(OrderStatus.PENDING)
                    .paymentStatus(PaymentStatus.PENDING)
                    .build();

            order.confirmPayment();

            assertThat(order.getPaymentStatus()).isEqualTo(PaymentStatus.PAID);
            assertThat(order.getStatus()).isEqualTo(OrderStatus.CONFIRMED);
            assertThat(order.getConfirmedAt()).isNotNull();
        }

        @Test
        @DisplayName("confirmPayment() should set paymentStatus PAID but keep status CANCELLED when already CANCELLED")
        void confirmPaymentFromCancelled() {
            Order order = Order.builder()
                    .status(OrderStatus.CANCELLED)
                    .paymentStatus(PaymentStatus.PENDING)
                    .build();

            order.confirmPayment();

            assertThat(order.getPaymentStatus()).isEqualTo(PaymentStatus.PAID);
            assertThat(order.getStatus()).isEqualTo(OrderStatus.CANCELLED);
        }

        @Test
        @DisplayName("failPayment() should mark paymentStatus FAILED without altering order status")
        void failPaymentShouldOnlyUpdatePaymentStatus() {
            Order order = Order.builder()
                    .status(OrderStatus.PENDING)
                    .paymentStatus(PaymentStatus.PENDING)
                    .build();

            order.failPayment();

            assertThat(order.getPaymentStatus()).isEqualTo(PaymentStatus.FAILED);
            assertThat(order.getStatus()).isEqualTo(OrderStatus.PENDING);
        }

        @Test
        @DisplayName("cancel() should set paymentStatus CANCELLED if unpaid, and transition status to CANCELLED")
        void cancelUnpaidOrder() {
            Order order = Order.builder()
                    .status(OrderStatus.PENDING)
                    .paymentStatus(PaymentStatus.PENDING)
                    .build();

            order.cancel();

            assertThat(order.getStatus()).isEqualTo(OrderStatus.CANCELLED);
            assertThat(order.getPaymentStatus()).isEqualTo(PaymentStatus.CANCELLED);
            assertThat(order.getCancelledAt()).isNotNull();
        }

        @Test
        @DisplayName("cancel() should preserve paymentStatus PAID when order was already paid")
        void cancelPaidOrderPreservesPaymentStatus() {
            Order order = Order.builder()
                    .status(OrderStatus.CONFIRMED)
                    .paymentStatus(PaymentStatus.PAID)
                    .build();

            order.cancel();

            assertThat(order.getStatus()).isEqualTo(OrderStatus.CANCELLED);
            assertThat(order.getPaymentStatus()).isEqualTo(PaymentStatus.PAID);
            assertThat(order.getCancelledAt()).isNotNull();
        }

        @Test
        @DisplayName("refundPayment() should set paymentStatus REFUNDED and transition CONFIRMED order to CANCELLED")
        void refundPaymentConfirmedOrder() {
            Order order = Order.builder()
                    .status(OrderStatus.CONFIRMED)
                    .paymentStatus(PaymentStatus.PAID)
                    .build();

            order.refundPayment();

            assertThat(order.getPaymentStatus()).isEqualTo(PaymentStatus.REFUNDED);
            assertThat(order.getStatus()).isEqualTo(OrderStatus.CANCELLED);
            assertThat(order.getCancelledAt()).isNotNull();
        }

        @Test
        @DisplayName("refundPayment() should set paymentStatus REFUNDED without changing status for DELIVERED order")
        void refundPaymentDeliveredOrder() {
            Order order = Order.builder()
                    .status(OrderStatus.DELIVERED)
                    .paymentStatus(PaymentStatus.PAID)
                    .build();

            order.refundPayment();

            assertThat(order.getPaymentStatus()).isEqualTo(PaymentStatus.REFUNDED);
            assertThat(order.getStatus()).isEqualTo(OrderStatus.DELIVERED);
        }

        @Test
        @DisplayName("refundPayment() should set paymentStatus REFUNDED without error if order is already CANCELLED")
        void refundPaymentAlreadyCancelledOrder() {
            Order order = Order.builder()
                    .status(OrderStatus.CANCELLED)
                    .paymentStatus(PaymentStatus.PAID)
                    .build();

            order.refundPayment();

            assertThat(order.getPaymentStatus()).isEqualTo(PaymentStatus.REFUNDED);
            assertThat(order.getStatus()).isEqualTo(OrderStatus.CANCELLED);
        }
    }
}
