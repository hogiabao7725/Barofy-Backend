package com.hogiabao7725.barofy.dto.order.response;

public record OrderShippingAddressResponse(
        String fullName,
        String phoneNumber,
        String streetAddress,
        String ward,
        String state,
        String city,
        String zipCode
) {}
