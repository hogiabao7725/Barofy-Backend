package com.hogiabao7725.barofy.dto.config.response;

import com.hogiabao7725.barofy.dto.config.model.PricingPolicy;

import java.math.BigDecimal;

public record PricingConfigResponse(
        BigDecimal vatRate,
        BigDecimal freeShippingThreshold,
        BigDecimal discountedShippingThreshold,
        BigDecimal baseShippingFee,
        BigDecimal discountedShippingFee
) {
    public static PricingConfigResponse from(PricingPolicy policy) {
        return new PricingConfigResponse(
                policy.vatRate(),
                policy.freeShippingThreshold(),
                policy.discountedShippingThreshold(),
                policy.baseShippingFee(),
                policy.discountedShippingFee()
        );
    }
}
