package com.hogiabao7725.barofy.entity;

import com.hogiabao7725.barofy.enums.OrderStatus;
import com.hogiabao7725.barofy.enums.PaymentMethod;
import com.hogiabao7725.barofy.enums.PaymentStatus;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.UuidGenerator;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "orders")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Order extends BaseEntity {

    @Id
    @UuidGenerator(style = UuidGenerator.Style.VERSION_7)
    @Column(name = "id", nullable = false, updatable = false)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @Column(name = "order_number", nullable = false, unique = true, length = 32)
    private String orderNumber;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 30)
    @Builder.Default
    private OrderStatus status = OrderStatus.PENDING;

    @Enumerated(EnumType.STRING)
    @Column(name = "payment_method", nullable = false, length = 30)
    @Builder.Default
    private PaymentMethod paymentMethod = PaymentMethod.STRIPE;

    @Enumerated(EnumType.STRING)
    @Column(name = "payment_status", nullable = false, length = 30)
    @Builder.Default
    private PaymentStatus paymentStatus = PaymentStatus.PENDING;

    @Column(name = "payment_intent_id", length = 100)
    private String paymentIntentId;

    @Column(name = "subtotal_amount", nullable = false, precision = 15, scale = 0)
    private BigDecimal subtotalAmount;

    @Column(name = "shipping_fee", nullable = false, precision = 15, scale = 0)
    @Builder.Default
    private BigDecimal shippingFee = BigDecimal.ZERO;

    @Column(name = "tax_amount", nullable = false, precision = 15, scale = 0)
    @Builder.Default
    private BigDecimal taxAmount = BigDecimal.ZERO;

    @Column(name = "total_amount", nullable = false, precision = 15, scale = 0)
    private BigDecimal totalAmount;

    @Column(name = "shipping_full_name", nullable = false, length = 100)
    private String shippingFullName;

    @Column(name = "shipping_phone_number", nullable = false, length = 20)
    private String shippingPhoneNumber;

    @Column(name = "shipping_street_address", nullable = false, length = 255)
    private String shippingStreetAddress;

    @Column(name = "shipping_ward", nullable = false, length = 100)
    private String shippingWard;

    @Column(name = "shipping_state", nullable = false, length = 100)
    private String shippingState;

    @Column(name = "shipping_city", nullable = false, length = 100)
    private String shippingCity;

    @Column(name = "shipping_zip_code", length = 20)
    private String shippingZipCode;

    @Column(name = "total_items", nullable = false)
    @Builder.Default
    private Integer totalItems = 1;

    @Column(name = "first_item_name", nullable = false)
    private String firstItemName;

    @Column(name = "first_item_image", nullable = false, length = 500)
    private String firstItemImage;

    @Column(name = "confirmed_at")
    private Instant confirmedAt;

    @Column(name = "shipped_at")
    private Instant shippedAt;

    @Column(name = "delivered_at")
    private Instant deliveredAt;

    @Column(name = "cancelled_at")
    private Instant cancelledAt;

    // Payment operations
    public void confirmPayment() {
        this.paymentStatus = PaymentStatus.PAID;
        if (canTransitionTo(OrderStatus.CONFIRMED)) {
            transitionTo(OrderStatus.CONFIRMED);
        }
    }

    public void failPayment() {
        this.paymentStatus = PaymentStatus.FAILED;
    }

    public void cancel() {
        if (this.paymentStatus != PaymentStatus.PAID) {
            this.paymentStatus = PaymentStatus.CANCELLED;
        }
        transitionTo(OrderStatus.CANCELLED);
    }

    public void refundPayment() {
        this.paymentStatus = PaymentStatus.REFUNDED;
        if (this.status == OrderStatus.CONFIRMED) {
            transitionTo(OrderStatus.CANCELLED);
        }
    }

    // Payment status checks

    public boolean isPaid() {
        return this.paymentStatus == PaymentStatus.PAID || this.status == OrderStatus.CONFIRMED;
    }

    public boolean canCancelByCustomer() {
        return this.status == OrderStatus.PENDING || this.status == OrderStatus.CONFIRMED;
    }

    // Order status transitions

    public boolean canTransitionTo(OrderStatus target) {
        if (target == null || this.status == target) {
            return false;
        }

        return switch (this.status) {
            case PENDING -> target == OrderStatus.CONFIRMED || target == OrderStatus.CANCELLED;
            case CONFIRMED -> target == OrderStatus.SHIPPED || target == OrderStatus.CANCELLED;
            case SHIPPED -> target == OrderStatus.DELIVERED || target == OrderStatus.CANCELLED;
            case DELIVERED, CANCELLED -> false;
        };
    }

    public void transitionTo(OrderStatus target) {
        if (!canTransitionTo(target)) {
            throw new IllegalStateException("Cannot transition order from " + this.status + " to " + target);
        }

        Instant now = Instant.now();
        this.status = target;
        switch (target) {
            case CONFIRMED -> {
                if (this.confirmedAt == null) {
                    this.confirmedAt = now;
                }
            }
            case SHIPPED -> this.shippedAt = now;
            case DELIVERED -> this.deliveredAt = now;
            case CANCELLED -> this.cancelledAt = now;
            default -> throw new IllegalStateException("Unexpected status: " + target);
        }
    }
}
