package com.hogiabao7725.barofy.dto.order.response;

import java.math.BigDecimal;

public record OrderPricingResponse(
        BigDecimal subtotalAmount,
        BigDecimal shippingFee,
        BigDecimal taxAmount,
        BigDecimal totalAmount
) {
}
