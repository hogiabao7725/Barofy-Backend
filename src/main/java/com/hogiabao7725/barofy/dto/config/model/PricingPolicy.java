package com.hogiabao7725.barofy.dto.config.model;

import java.math.BigDecimal;

public record PricingPolicy(
        BigDecimal vatRate,
        BigDecimal freeShippingThreshold,
        BigDecimal discountedShippingThreshold,
        BigDecimal baseShippingFee,
        BigDecimal discountedShippingFee
) {
    public static final PricingPolicy DEFAULT = new PricingPolicy(
            new BigDecimal("0.07"),
            BigDecimal.valueOf(2_000_000L),
            BigDecimal.valueOf(1_000_000L),
            BigDecimal.valueOf(30_000L),
            BigDecimal.valueOf(15_000L)
    );
}
