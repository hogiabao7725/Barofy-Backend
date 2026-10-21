package com.hogiabao7725.barofy.dto.category.response;

import java.util.UUID;

public record CategorySummaryResponse(
        UUID id,
        String name,
        String imageUrl,
        String description
) {}
