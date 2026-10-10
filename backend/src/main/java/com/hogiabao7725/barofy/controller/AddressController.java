package com.hogiabao7725.barofy.controller;

import com.hogiabao7725.barofy.dto.address.request.AddressCreateRequest;
import com.hogiabao7725.barofy.dto.address.response.AddressResponse;
import com.hogiabao7725.barofy.dto.common.ApiResponse;
import com.hogiabao7725.barofy.security.jwt.UserPrincipal;
import com.hogiabao7725.barofy.service.AddressService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/addresses")
@RequiredArgsConstructor
public class AddressController {

    private final AddressService addressService;

    @GetMapping
    public ApiResponse<List<AddressResponse>> getMyAddresses(
            @AuthenticationPrincipal UserPrincipal principal
    ) {
        List<AddressResponse> response = addressService.getMyAddresses(principal.id());
        return ApiResponse.success("Addresses retrieved successfully", response);
    }

    @GetMapping("/default")
    public ApiResponse<AddressResponse> getDefaultAddress(
            @AuthenticationPrincipal UserPrincipal principal
    ) {
        AddressResponse response = addressService.getDefaultAddress(principal.id());
        return ApiResponse.success("Default address retrieved successfully", response);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ApiResponse<AddressResponse> createAddress(
            @AuthenticationPrincipal UserPrincipal principal,
            @Valid @RequestBody AddressCreateRequest request
    ) {
        AddressResponse response = addressService.createAddress(principal.id(), request);
        return ApiResponse.success("Address created successfully", response);
    }
}
