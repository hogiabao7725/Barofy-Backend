package com.hogiabao7725.barofy.dto.order.response;

public record OrderItemPreviewResponse(
        int totalItems,
        String firstItemName,
        String firstItemImage
) {}
