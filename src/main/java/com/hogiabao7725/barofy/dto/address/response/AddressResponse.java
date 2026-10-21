package com.hogiabao7725.barofy.dto.address.response;

import java.time.Instant;
import java.util.UUID;

public record AddressResponse(
        UUID id,
        String label,
        String fullName,
        String phoneNumber,
        String streetAddress,
        String ward,
        String state,
        String city,
        String zipCode,
        boolean isDefault,
        Instant createdAt,
        Instant updatedAt
) {}
