package com.hogiabao7725.barofy.service.impl;

import com.hogiabao7725.barofy.dto.address.request.AddressRequest;
import com.hogiabao7725.barofy.dto.address.response.AddressResponse;
import com.hogiabao7725.barofy.entity.Address;
import com.hogiabao7725.barofy.entity.User;
import com.hogiabao7725.barofy.exception.AppException;
import com.hogiabao7725.barofy.exception.ErrorCode;
import com.hogiabao7725.barofy.mapper.AddressMapper;
import com.hogiabao7725.barofy.repository.AddressRepository;
import com.hogiabao7725.barofy.service.AddressService;
import com.hogiabao7725.barofy.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class AddressServiceImpl implements AddressService {

    private static final int MAX_ADDRESS_LIMIT = 10;

    private final AddressRepository addressRepository;
    private final UserService userService;
    private final AddressMapper addressMapper;

    @Override
    @Transactional(readOnly = true)
    public List<AddressResponse> getMyAddresses(UUID userId) {
        return addressRepository.findByUserIdOrderByDefaultAddressDescCreatedAtDesc(userId)
                .stream()
                .map(addressMapper::toResponse)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public AddressResponse getDefaultAddress(UUID userId) {
        Address address = addressRepository.findByUserIdAndDefaultAddressTrue(userId)
                .orElseThrow(() -> new AppException(ErrorCode.ADDRESS_NOT_FOUND, "Default address not found"));
        return addressMapper.toResponse(address);
    }

    @Override
    @Transactional(readOnly = true)
    public AddressResponse getAddressById(UUID userId, UUID id) {
        Address address = addressRepository.findByIdAndUserId(id, userId)
                .orElseThrow(() -> new AppException(ErrorCode.ADDRESS_NOT_FOUND));
        return addressMapper.toResponse(address);
    }

    @Override
    @Transactional
    public AddressResponse createAddress(UUID userId, AddressRequest request) {
        long currentCount = addressRepository.countByUserId(userId);
        if (currentCount >= MAX_ADDRESS_LIMIT) {
            throw new AppException(ErrorCode.ADDRESS_LIMIT_EXCEEDED);
        }

        boolean shouldBeDefault = (currentCount == 0) || Boolean.TRUE.equals(request.isDefault());
        if (shouldBeDefault && currentCount > 0) {
            addressRepository.resetDefaultAddressByUserId(userId);
        }

        User user = userService.getReferenceById(userId);
        Address address = addressMapper.toEntity(request);
        address.setUser(user);
        address.setDefaultAddress(shouldBeDefault);

        Address savedAddress = addressRepository.save(address);
        return addressMapper.toResponse(savedAddress);
    }

    @Override
    @Transactional
    public AddressResponse updateAddress(UUID userId, UUID id, AddressRequest request) {
        Address address = addressRepository.findByIdAndUserId(id, userId)
                .orElseThrow(() -> new AppException(ErrorCode.ADDRESS_NOT_FOUND));

        addressMapper.updateEntityFromRequest(request, address);

        boolean currentIsDefault = address.isDefaultAddress();
        boolean requestIsDefault = Boolean.TRUE.equals(request.isDefault());

        if (requestIsDefault && !currentIsDefault) {
            addressRepository.resetDefaultAddressByUserId(userId);
            address.setDefaultAddress(true);
        } else if (currentIsDefault) {
            address.setDefaultAddress(true);
        } else {
            address.setDefaultAddress(false);
        }

        Address updatedAddress = addressRepository.save(address);
        return addressMapper.toResponse(updatedAddress);
    }

    @Override
    @Transactional
    public AddressResponse setDefaultAddress(UUID userId, UUID id) {
        Address address = addressRepository.findByIdAndUserId(id, userId)
                .orElseThrow(() -> new AppException(ErrorCode.ADDRESS_NOT_FOUND));

        if (address.isDefaultAddress()) {
            return addressMapper.toResponse(address);
        }

        addressRepository.resetDefaultAddressByUserId(userId);
        address.setDefaultAddress(true);

        Address updatedAddress = addressRepository.save(address);
        return addressMapper.toResponse(updatedAddress);
    }

    @Override
    @Transactional
    public void deleteAddress(UUID userId, UUID id) {
        Address address = addressRepository.findByIdAndUserId(id, userId)
                .orElseThrow(() -> new AppException(ErrorCode.ADDRESS_NOT_FOUND));

        boolean wasDefault = address.isDefaultAddress();
        addressRepository.delete(address);
        addressRepository.flush();

        if (wasDefault) {
            addressRepository.findFirstByUserIdOrderByCreatedAtDesc(userId)
                    .ifPresent(nextDefault -> {
                        nextDefault.setDefaultAddress(true);
                        addressRepository.save(nextDefault);
                    });
        }
    }
}
