package com.hogiabao7725.barofy.dto.order.response;

import java.util.UUID;

public record OrderCustomerResponse(
        UUID id,
        String name,
        String email
) {}
