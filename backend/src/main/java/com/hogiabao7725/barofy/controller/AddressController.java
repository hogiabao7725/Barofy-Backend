package com.hogiabao7725.barofy.controller;

import com.hogiabao7725.barofy.dto.address.request.AddressRequest;
import com.hogiabao7725.barofy.dto.address.response.AddressResponse;
import com.hogiabao7725.barofy.dto.common.ApiResponse;
import com.hogiabao7725.barofy.exception.ErrorCode;
import com.hogiabao7725.barofy.security.jwt.UserPrincipal;
import com.hogiabao7725.barofy.service.AddressService;
import com.hogiabao7725.barofy.util.IdParser;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.UUID;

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

    @GetMapping("/{id}")
    public ApiResponse<AddressResponse> getAddressById(
            @AuthenticationPrincipal UserPrincipal principal,
            @PathVariable String id
    ) {
        UUID addressId = IdParser.parseUuid(id, ErrorCode.ADDRESS_NOT_FOUND);
        AddressResponse response = addressService.getAddressById(principal.id(), addressId);
        return ApiResponse.success("Address retrieved successfully", response);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ApiResponse<AddressResponse> createAddress(
            @AuthenticationPrincipal UserPrincipal principal,
            @Valid @RequestBody AddressRequest request
    ) {
        AddressResponse response = addressService.createAddress(principal.id(), request);
        return ApiResponse.success("Address created successfully", response);
    }

    @PutMapping("/{id}")
    public ApiResponse<AddressResponse> updateAddress(
            @AuthenticationPrincipal UserPrincipal principal,
            @PathVariable String id,
            @Valid @RequestBody AddressRequest request
    ) {
        UUID addressId = IdParser.parseUuid(id, ErrorCode.ADDRESS_NOT_FOUND);
        AddressResponse response = addressService.updateAddress(principal.id(), addressId, request);
        return ApiResponse.success("Address updated successfully", response);
    }

    @PatchMapping("/{id}/default")
    public ApiResponse<AddressResponse> setDefaultAddress(
            @AuthenticationPrincipal UserPrincipal principal,
            @PathVariable String id
    ) {
        UUID addressId = IdParser.parseUuid(id, ErrorCode.ADDRESS_NOT_FOUND);
        AddressResponse response = addressService.setDefaultAddress(principal.id(), addressId);
        return ApiResponse.success("Address set as default successfully", response);
    }

    @DeleteMapping("/{id}")
    public ApiResponse<Void> deleteAddress(
            @AuthenticationPrincipal UserPrincipal principal,
            @PathVariable String id
    ) {
        UUID addressId = IdParser.parseUuid(id, ErrorCode.ADDRESS_NOT_FOUND);
        addressService.deleteAddress(principal.id(), addressId);
        return ApiResponse.success("Address deleted successfully");
    }
}
