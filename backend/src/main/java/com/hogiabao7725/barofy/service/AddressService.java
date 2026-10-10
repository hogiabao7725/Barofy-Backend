package com.hogiabao7725.barofy.service;

import com.hogiabao7725.barofy.dto.address.request.AddressCreateRequest;
import com.hogiabao7725.barofy.dto.address.response.AddressResponse;

import java.util.UUID;

public interface AddressService {

    AddressResponse createAddress(UUID userId, AddressCreateRequest request);
}
