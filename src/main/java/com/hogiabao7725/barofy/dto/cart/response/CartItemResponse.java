package com.hogiabao7725.barofy.dto.cart.response;

import java.math.BigDecimal;
import java.util.UUID;

public record CartItemResponse(
        UUID id,
        Integer quantity,
        BigDecimal subtotal,
        boolean isAvailable,
        CartProductResponse product
) {}
