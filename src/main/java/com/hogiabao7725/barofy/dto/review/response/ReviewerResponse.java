package com.hogiabao7725.barofy.dto.review.response;

import java.util.UUID;

public record ReviewerResponse(
        UUID id,
        String fullName,
        String avatarUrl
) {}
