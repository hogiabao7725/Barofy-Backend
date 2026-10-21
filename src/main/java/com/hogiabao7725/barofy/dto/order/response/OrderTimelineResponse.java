package com.hogiabao7725.barofy.dto.order.response;

import java.time.Instant;

public record OrderTimelineResponse(
        Instant createdAt,
        Instant confirmedAt,
        Instant shippedAt,
        Instant deliveredAt,
        Instant cancelledAt
) {}
