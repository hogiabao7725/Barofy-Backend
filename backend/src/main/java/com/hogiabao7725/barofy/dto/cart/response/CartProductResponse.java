package com.hogiabao7725.barofy.dto.cart.response;

import java.math.BigDecimal;
import java.util.UUID;

public record CartProductResponse(
        UUID id,
        String name,
        String imageUrl,
        BigDecimal price,
        Integer stock
) {}
