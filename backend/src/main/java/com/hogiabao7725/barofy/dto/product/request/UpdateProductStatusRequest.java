package com.hogiabao7725.barofy.dto.product.request;

import jakarta.validation.constraints.NotNull;

public record UpdateProductStatusRequest(
        @NotNull(message = "Status isActive is required")
        Boolean isActive
) {}
