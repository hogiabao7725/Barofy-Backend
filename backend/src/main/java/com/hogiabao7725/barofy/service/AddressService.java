package com.hogiabao7725.barofy.service;

import com.hogiabao7725.barofy.dto.address.request.AddressCreateRequest;
import com.hogiabao7725.barofy.dto.address.response.AddressResponse;

import java.util.List;
import java.util.UUID;

public interface AddressService {

    AddressResponse createAddress(UUID userId, AddressCreateRequest request);

    List<AddressResponse> getMyAddresses(UUID userId);

    AddressResponse getDefaultAddress(UUID userId);

    AddressResponse getAddressById(UUID userId, UUID id);
}
