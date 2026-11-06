package com.hogiabao7725.barofy.dto.order.request;

import com.hogiabao7725.barofy.enums.OrderStatus;

public record OrderFilterRequest(
        OrderStatus status,
        String sort
) {}
