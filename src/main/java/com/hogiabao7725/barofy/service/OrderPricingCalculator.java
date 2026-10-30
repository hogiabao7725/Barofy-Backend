package com.hogiabao7725.barofy.service;

import com.hogiabao7725.barofy.dto.config.model.PricingPolicy;
import com.hogiabao7725.barofy.dto.order.model.OrderPricing;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Objects;

@Component
@RequiredArgsConstructor
public class OrderPricingCalculator {

    private final SystemSettingService systemSettingService;

    public OrderPricing calculate(BigDecimal subtotal) {
        Objects.requireNonNull(subtotal, "Subtotal must not be null");
        if (subtotal.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("Subtotal must not be negative");
        }

        PricingPolicy policy = systemSettingService.getPricingPolicy();

        BigDecimal shippingFee = calculateShippingFee(subtotal, policy);
        BigDecimal taxAmount = subtotal.multiply(policy.vatRate()).setScale(0, RoundingMode.HALF_UP);
        BigDecimal totalAmount = subtotal.add(shippingFee).add(taxAmount);

        return new OrderPricing(subtotal, shippingFee, taxAmount, totalAmount);
    }

    private BigDecimal calculateShippingFee(BigDecimal subtotal, PricingPolicy policy) {
        if (subtotal.compareTo(policy.freeShippingThreshold()) >= 0) {
            return BigDecimal.ZERO;
        }
        if (subtotal.compareTo(policy.discountedShippingThreshold()) >= 0) {
            return policy.discountedShippingFee();
        }
        return policy.baseShippingFee();
    }
}
