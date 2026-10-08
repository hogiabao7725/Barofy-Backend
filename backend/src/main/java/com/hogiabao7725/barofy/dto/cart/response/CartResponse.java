package com.hogiabao7725.barofy.dto.cart.response;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

public record CartResponse(
        UUID id,
        Integer totalQuantity,
        BigDecimal totalPrice,
        List<CartItemResponse> items
) {}
