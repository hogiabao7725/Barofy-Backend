package com.hogiabao7725.barofy.dto.category.request;

import jakarta.validation.constraints.NotNull;

public record UpdateCategoryStatusRequest(
        @NotNull(message = "Status isActive is required")
        Boolean isActive
) {}
