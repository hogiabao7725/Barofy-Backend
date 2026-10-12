package com.hogiabao7725.barofy.dto.order.request;

import com.hogiabao7725.barofy.enums.OrderStatus;
import jakarta.validation.constraints.NotNull;

public record UpdateOrderStatusRequest(
        @NotNull(message = "Order status is required")
        OrderStatus status
) {}
