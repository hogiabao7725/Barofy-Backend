package com.hogiabao7725.barofy.dto.product.request;

import java.math.BigDecimal;
import java.util.UUID;

public record ProductFilterRequest(
        String search,
        UUID categoryId,
        BigDecimal minPrice,
        BigDecimal maxPrice,
        String sort
) {}
