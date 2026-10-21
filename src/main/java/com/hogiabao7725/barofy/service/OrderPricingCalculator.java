package com.hogiabao7725.barofy.service;

import com.hogiabao7725.barofy.dto.order.model.OrderPricing;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Objects;

@Component
public class OrderPricingCalculator {

    // Thresholds
    public static final BigDecimal FREE_SHIPPING_MIN_SUBTOTAL = BigDecimal.valueOf(2_000_000L);
    public static final BigDecimal DISCOUNTED_SHIPPING_MIN_SUBTOTAL = BigDecimal.valueOf(1_000_000L);

    // Shipping Fees
    public static final BigDecimal BASE_SHIPPING_FEE = BigDecimal.valueOf(30_000L);
    public static final BigDecimal DISCOUNTED_SHIPPING_FEE = BigDecimal.valueOf(15_000L);

    // Tax
    public static final BigDecimal VAT_RATE = new BigDecimal("0.07");

    public OrderPricing calculate(BigDecimal subtotal) {
        Objects.requireNonNull(subtotal, "Subtotal must not be null");
        if (subtotal.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("Subtotal must not be negative");
        }

        BigDecimal shippingFee = calculateShippingFee(subtotal);
        BigDecimal taxAmount = subtotal.multiply(VAT_RATE).setScale(0, RoundingMode.HALF_UP);
        BigDecimal totalAmount = subtotal.add(shippingFee).add(taxAmount);

        return new OrderPricing(subtotal, shippingFee, taxAmount, totalAmount);
    }

    private BigDecimal calculateShippingFee(BigDecimal subtotal) {
        if (subtotal.compareTo(FREE_SHIPPING_MIN_SUBTOTAL) >= 0) {
            return BigDecimal.ZERO;
        }
        if (subtotal.compareTo(DISCOUNTED_SHIPPING_MIN_SUBTOTAL) >= 0) {
            return DISCOUNTED_SHIPPING_FEE;
        }
        return BASE_SHIPPING_FEE;
    }
}