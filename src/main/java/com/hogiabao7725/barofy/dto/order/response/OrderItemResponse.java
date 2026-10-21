package com.hogiabao7725.barofy.dto.order.response;

import java.math.BigDecimal;
import java.util.UUID;

public record OrderItemResponse(
        UUID id,
        UUID productId,
        String productName,
        BigDecimal price,
        Integer quantity,
        BigDecimal subtotal,
        String productImage
) {}
