package com.hogiabao7725.barofy.dto.order.model;

import java.math.BigDecimal;

public record OrderPricing(
        BigDecimal subtotalAmount,
        BigDecimal shippingFee,
        BigDecimal taxAmount,
        BigDecimal totalAmount
) {}
