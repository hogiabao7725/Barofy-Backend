package com.hogiabao7725.barofy.service.impl;

import com.hogiabao7725.barofy.dto.address.request.AddressRequest;
import com.hogiabao7725.barofy.dto.address.response.AddressResponse;
import com.hogiabao7725.barofy.entity.Address;
import com.hogiabao7725.barofy.entity.User;
import com.hogiabao7725.barofy.exception.AppException;
import com.hogiabao7725.barofy.exception.ErrorCode;
import com.hogiabao7725.barofy.mapper.AddressMapper;
import com.hogiabao7725.barofy.repository.AddressRepository;
import com.hogiabao7725.barofy.service.UserService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mapstruct.factory.Mappers;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Spy;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AddressServiceImplTest {

    @Mock
    private AddressRepository addressRepository;

    @Mock
    private UserService userService;

    @Spy
    private AddressMapper addressMapper = Mappers.getMapper(AddressMapper.class);

    @InjectMocks
    private AddressServiceImpl addressService;

    private UUID userId;
    private User sampleUser;
    private AddressRequest defaultRequest;

    @BeforeEach
    void setUp() {
        userId = UUID.randomUUID();
        sampleUser = User.builder()
                .id(userId)
                .email("user@example.com")
                .name("Test User")
                .build();

        defaultRequest = new AddressRequest(
                "Nhà riêng",
                "Hồ Gia Bảo",
                "+84901234567",
                "123 Nguyễn Huệ",
                "Phường Bến Nghé",
                "Quận 1",
                "Thành phố Hồ Chí Minh",
                null,
                false
        );
    }

    @Nested
    @DisplayName("createAddress()")
    class CreateAddressTests {

        @Test
        @DisplayName("Should auto-set default to true when user has 0 addresses")
        void createAddress_WhenFirstAddress_ShouldAutoSetDefaultTrue() {
            // Arrange
            when(addressRepository.countByUserId(userId)).thenReturn(0L);
            when(userService.getReferenceById(userId)).thenReturn(sampleUser);
            when(addressRepository.save(any(Address.class))).thenAnswer(invocation -> {
                Address toSave = invocation.getArgument(0);
                ReflectionTestUtils.setField(toSave, "id", UUID.randomUUID());
                ReflectionTestUtils.setField(toSave, "createdAt", Instant.now());
                ReflectionTestUtils.setField(toSave, "updatedAt", Instant.now());
                return toSave;
            });

            // Act
            AddressResponse response = addressService.createAddress(userId, defaultRequest);

            // Assert
            assertThat(response).isNotNull();
            assertThat(response.isDefault()).isTrue();
            assertThat(response.label()).isEqualTo("Nhà riêng");

            ArgumentCaptor<Address> captor = ArgumentCaptor.forClass(Address.class);
            verify(addressRepository).save(captor.capture());
            Address saved = captor.getValue();
            assertThat(saved.isDefaultAddress()).isTrue();
            assertThat(saved.getUser()).isEqualTo(sampleUser);
            verify(addressRepository, never()).resetDefaultAddressByUserId(any());
        }

        @Test
        @DisplayName("Should reset existing default when isDefault is requested on new address")
        void createAddress_WhenNotFirstAndIsDefaultTrue_ShouldResetOldDefaultAndSetDefaultTrue() {
            // Arrange
            AddressRequest requestWithDefault = new AddressRequest(
                    "Văn phòng",
                    "Hồ Gia Bảo",
                    "+84901234567",
                    "456 Lê Lợi",
                    "Phường Bến Thành",
                    "Quận 1",
                    "Thành phố Hồ Chí Minh",
                    null,
                    true
            );

            when(addressRepository.countByUserId(userId)).thenReturn(2L);
            when(userService.getReferenceById(userId)).thenReturn(sampleUser);
            when(addressRepository.save(any(Address.class))).thenAnswer(invocation -> {
                Address toSave = invocation.getArgument(0);
                ReflectionTestUtils.setField(toSave, "id", UUID.randomUUID());
                ReflectionTestUtils.setField(toSave, "createdAt", Instant.now());
                ReflectionTestUtils.setField(toSave, "updatedAt", Instant.now());
                return toSave;
            });

            // Act
            AddressResponse response = addressService.createAddress(userId, requestWithDefault);

            // Assert
            assertThat(response).isNotNull();
            assertThat(response.isDefault()).isTrue();
            verify(addressRepository).resetDefaultAddressByUserId(userId);

            ArgumentCaptor<Address> captor = ArgumentCaptor.forClass(Address.class);
            verify(addressRepository).save(captor.capture());
            assertThat(captor.getValue().isDefaultAddress()).isTrue();
        }

        @Test
        @DisplayName("Should create address as non-default when user already has addresses and isDefault is false")
        void createAddress_WhenNotFirstAndIsDefaultFalse_ShouldKeepDefaultFalse() {
            // Arrange
            when(addressRepository.countByUserId(userId)).thenReturn(1L);
            when(userService.getReferenceById(userId)).thenReturn(sampleUser);
            when(addressRepository.save(any(Address.class))).thenAnswer(invocation -> {
                Address toSave = invocation.getArgument(0);
                ReflectionTestUtils.setField(toSave, "id", UUID.randomUUID());
                ReflectionTestUtils.setField(toSave, "createdAt", Instant.now());
                ReflectionTestUtils.setField(toSave, "updatedAt", Instant.now());
                return toSave;
            });

            // Act
            AddressResponse response = addressService.createAddress(userId, defaultRequest);

            // Assert
            assertThat(response).isNotNull();
            assertThat(response.isDefault()).isFalse();
            verify(addressRepository, never()).resetDefaultAddressByUserId(any());

            ArgumentCaptor<Address> captor = ArgumentCaptor.forClass(Address.class);
            verify(addressRepository).save(captor.capture());
            assertThat(captor.getValue().isDefaultAddress()).isFalse();
        }

        @Test
        @DisplayName("Should throw ADDRESS_LIMIT_EXCEEDED when user already has 10 addresses")
        void createAddress_WhenMaxLimitReached_ShouldThrowAppException() {
            // Arrange
            when(addressRepository.countByUserId(userId)).thenReturn(10L);

            // Act & Assert
            assertThatThrownBy(() -> addressService.createAddress(userId, defaultRequest))
                    .isInstanceOf(AppException.class)
                    .satisfies(ex -> assertThat(((AppException) ex).getErrorCode())
                            .isEqualTo(ErrorCode.ADDRESS_LIMIT_EXCEEDED));

            verify(addressRepository, never()).save(any());
        }
    }

    @Nested
    @DisplayName("getMyAddresses()")
    class GetMyAddressesTests {

        @Test
        @DisplayName("Should return list of addresses sorted with default first")
        void getMyAddresses_WhenAddressesExist_ShouldReturnMappedResponses() {
            // Arrange
            Instant now = Instant.now();
            UUID addr1Id = UUID.randomUUID();
            UUID addr2Id = UUID.randomUUID();

            Address addr1 = Address.builder()
                    .user(sampleUser)
                    .label("Nhà riêng")
                    .fullName("Hồ Gia Bảo")
                    .phoneNumber("+84901234567")
                    .streetAddress("123 Nguyễn Huệ")
                    .ward("Phường Bến Nghé")
                    .state("Quận 1")
                    .city("TP.HCM")
                    .defaultAddress(true)
                    .build();
            ReflectionTestUtils.setField(addr1, "id", addr1Id);
            ReflectionTestUtils.setField(addr1, "createdAt", now);
            ReflectionTestUtils.setField(addr1, "updatedAt", now);

            Address addr2 = Address.builder()
                    .user(sampleUser)
                    .label("Văn phòng")
                    .fullName("Hồ Gia Bảo")
                    .phoneNumber("+84909876543")
                    .streetAddress("456 Lê Lợi")
                    .ward("Phường Bến Thành")
                    .state("Quận 1")
                    .city("TP.HCM")
                    .defaultAddress(false)
                    .build();
            ReflectionTestUtils.setField(addr2, "id", addr2Id);
            ReflectionTestUtils.setField(addr2, "createdAt", now.minusSeconds(3600));
            ReflectionTestUtils.setField(addr2, "updatedAt", now.minusSeconds(3600));

            when(addressRepository.findByUserIdOrderByDefaultAddressDescCreatedAtDesc(userId))
                    .thenReturn(List.of(addr1, addr2));

            // Act
            List<AddressResponse> result = addressService.getMyAddresses(userId);

            // Assert
            assertThat(result).hasSize(2);

            AddressResponse first = result.get(0);
            assertThat(first.id()).isEqualTo(addr1Id);
            assertThat(first.label()).isEqualTo("Nhà riêng");
            assertThat(first.isDefault()).isTrue();

            AddressResponse second = result.get(1);
            assertThat(second.id()).isEqualTo(addr2Id);
            assertThat(second.label()).isEqualTo("Văn phòng");
            assertThat(second.isDefault()).isFalse();

            verify(addressRepository).findByUserIdOrderByDefaultAddressDescCreatedAtDesc(userId);
        }

        @Test
        @DisplayName("Should return empty list when user has no addresses")
        void getMyAddresses_WhenNoAddresses_ShouldReturnEmptyList() {
            // Arrange
            when(addressRepository.findByUserIdOrderByDefaultAddressDescCreatedAtDesc(userId))
                    .thenReturn(List.of());

            // Act
            List<AddressResponse> result = addressService.getMyAddresses(userId);

            // Assert
            assertThat(result).isEmpty();
            verify(addressRepository).findByUserIdOrderByDefaultAddressDescCreatedAtDesc(userId);
        }
    }

    @Nested
    @DisplayName("getDefaultAddress()")
    class GetDefaultAddressTests {

        @Test
        @DisplayName("Should return default address response when default address exists")
        void getDefaultAddress_WhenExists_ShouldReturnResponse() {
            // Arrange
            Instant now = Instant.now();
            UUID addrId = UUID.randomUUID();
            Address defaultAddr = Address.builder()
                    .user(sampleUser)
                    .label("Nhà riêng")
                    .fullName("Hồ Gia Bảo")
                    .phoneNumber("+84901234567")
                    .streetAddress("123 Nguyễn Huệ")
                    .ward("Phường Bến Nghé")
                    .state("Quận 1")
                    .city("TP.HCM")
                    .defaultAddress(true)
                    .build();
            ReflectionTestUtils.setField(defaultAddr, "id", addrId);
            ReflectionTestUtils.setField(defaultAddr, "createdAt", now);
            ReflectionTestUtils.setField(defaultAddr, "updatedAt", now);

            when(addressRepository.findByUserIdAndDefaultAddressTrue(userId))
                    .thenReturn(Optional.of(defaultAddr));

            // Act
            AddressResponse response = addressService.getDefaultAddress(userId);

            // Assert
            assertThat(response).isNotNull();
            assertThat(response.id()).isEqualTo(addrId);
            assertThat(response.label()).isEqualTo("Nhà riêng");
            assertThat(response.isDefault()).isTrue();

            verify(addressRepository).findByUserIdAndDefaultAddressTrue(userId);
        }

        @Test
        @DisplayName("Should throw ADDRESS_NOT_FOUND when user has no default address")
        void getDefaultAddress_WhenNotFound_ShouldThrowAppException() {
            // Arrange
            when(addressRepository.findByUserIdAndDefaultAddressTrue(userId))
                    .thenReturn(Optional.empty());

            // Act & Assert
            assertThatThrownBy(() -> addressService.getDefaultAddress(userId))
                    .isInstanceOf(AppException.class)
                    .satisfies(ex -> {
                        AppException appEx = (AppException) ex;
                        assertThat(appEx.getErrorCode()).isEqualTo(ErrorCode.ADDRESS_NOT_FOUND);
                        assertThat(appEx.getMessage()).isEqualTo("Default address not found");
                    });

            verify(addressRepository).findByUserIdAndDefaultAddressTrue(userId);
        }
    }

    @Nested
    @DisplayName("getAddressById()")
    class GetAddressByIdTests {

        @Test
        @DisplayName("Should return address response when address exists and belongs to user")
        void getAddressById_WhenExistsAndBelongsToUser_ShouldReturnResponse() {
            // Arrange
            Instant now = Instant.now();
            UUID addrId = UUID.randomUUID();
            Address addr = Address.builder()
                    .user(sampleUser)
                    .label("Văn phòng")
                    .fullName("Hồ Gia Bảo")
                    .phoneNumber("+84909876543")
                    .streetAddress("456 Lê Lợi")
                    .ward("Phường Bến Thành")
                    .state("Quận 1")
                    .city("TP.HCM")
                    .defaultAddress(false)
                    .build();
            ReflectionTestUtils.setField(addr, "id", addrId);
            ReflectionTestUtils.setField(addr, "createdAt", now);
            ReflectionTestUtils.setField(addr, "updatedAt", now);

            when(addressRepository.findByIdAndUserId(addrId, userId))
                    .thenReturn(Optional.of(addr));

            // Act
            AddressResponse response = addressService.getAddressById(userId, addrId);

            // Assert
            assertThat(response).isNotNull();
            assertThat(response.id()).isEqualTo(addrId);
            assertThat(response.label()).isEqualTo("Văn phòng");
            assertThat(response.isDefault()).isFalse();

            verify(addressRepository).findByIdAndUserId(addrId, userId);
        }

        @Test
        @DisplayName("Should throw ADDRESS_NOT_FOUND when address does not exist or belongs to another user")
        void getAddressById_WhenNotFound_ShouldThrowAppException() {
            // Arrange
            UUID addrId = UUID.randomUUID();
            when(addressRepository.findByIdAndUserId(addrId, userId))
                    .thenReturn(Optional.empty());

            // Act & Assert
            assertThatThrownBy(() -> addressService.getAddressById(userId, addrId))
                    .isInstanceOf(AppException.class)
                    .satisfies(ex -> assertThat(((AppException) ex).getErrorCode())
                            .isEqualTo(ErrorCode.ADDRESS_NOT_FOUND));

            verify(addressRepository).findByIdAndUserId(addrId, userId);
        }
    }

    @Nested
    @DisplayName("updateAddress()")
    class UpdateAddressTests {

        private UUID addrId;
        private Address existingAddress;
        private AddressRequest updateRequest;

        @BeforeEach
        void setUpUpdate() {
            addrId = UUID.randomUUID();
            existingAddress = Address.builder()
                    .user(sampleUser)
                    .label("Nhà riêng")
                    .fullName("Hồ Gia Bảo")
                    .phoneNumber("+84901234567")
                    .streetAddress("123 Nguyễn Huệ")
                    .ward("Phường Bến Nghé")
                    .state("Quận 1")
                    .city("TP.HCM")
                    .defaultAddress(false)
                    .build();
            ReflectionTestUtils.setField(existingAddress, "id", addrId);
            ReflectionTestUtils.setField(existingAddress, "createdAt", Instant.now());
            ReflectionTestUtils.setField(existingAddress, "updatedAt", Instant.now());

            updateRequest = new AddressRequest(
                    "Văn phòng mới",
                    "Gia Bảo Hồ",
                    "+84909876543",
                    "456 Lê Lợi",
                    "Phường Bến Thành",
                    "Quận 1",
                    "TP.HCM",
                    "70000",
                    true
            );
        }

        @Test
        @DisplayName("Should throw ADDRESS_NOT_FOUND when address does not exist")
        void updateAddress_WhenNotFound_ShouldThrowAppException() {
            // Arrange
            when(addressRepository.findByIdAndUserId(addrId, userId))
                    .thenReturn(Optional.empty());

            // Act & Assert
            assertThatThrownBy(() -> addressService.updateAddress(userId, addrId, updateRequest))
                    .isInstanceOf(AppException.class)
                    .satisfies(ex -> assertThat(((AppException) ex).getErrorCode())
                            .isEqualTo(ErrorCode.ADDRESS_NOT_FOUND));

            verify(addressRepository, never()).save(any());
        }

        @Test
        @DisplayName("Should reset other default and set default to true when isDefault updated to true")
        void updateAddress_WhenSettingDefaultTrueOnNonDefault_ShouldResetOldDefaultAndSetDefaultTrue() {
            // Arrange
            existingAddress.setDefaultAddress(false);
            when(addressRepository.findByIdAndUserId(addrId, userId))
                    .thenReturn(Optional.of(existingAddress));
            when(addressRepository.save(any(Address.class))).thenAnswer(invocation -> invocation.getArgument(0));

            // Act
            AddressResponse response = addressService.updateAddress(userId, addrId, updateRequest);

            // Assert
            assertThat(response).isNotNull();
            assertThat(response.label()).isEqualTo("Văn phòng mới");
            assertThat(response.isDefault()).isTrue();

            verify(addressRepository).resetDefaultAddressByUserId(userId);

            ArgumentCaptor<Address> captor = ArgumentCaptor.forClass(Address.class);
            verify(addressRepository).save(captor.capture());
            Address saved = captor.getValue();
            assertThat(saved.isDefaultAddress()).isTrue();
            assertThat(saved.getLabel()).isEqualTo("Văn phòng mới");
            assertThat(saved.getFullName()).isEqualTo("Gia Bảo Hồ");
        }

        @Test
        @DisplayName("Should keep default true when address is currently default even if request sends isDefault false")
        void updateAddress_WhenCurrentlyDefaultAndRequestIsDefaultFalse_ShouldKeepDefaultTrue() {
            // Arrange
            existingAddress.setDefaultAddress(true);
            AddressRequest unsetDefaultRequest = new AddressRequest(
                    "Nhà riêng",
                    "Hồ Gia Bảo",
                    "+84901234567",
                    "123 Nguyễn Huệ",
                    "Phường Bến Nghé",
                    "Quận 1",
                    "TP.HCM",
                    null,
                    false
            );

            when(addressRepository.findByIdAndUserId(addrId, userId))
                    .thenReturn(Optional.of(existingAddress));
            when(addressRepository.save(any(Address.class))).thenAnswer(invocation -> invocation.getArgument(0));

            // Act
            AddressResponse response = addressService.updateAddress(userId, addrId, unsetDefaultRequest);

            // Assert
            assertThat(response).isNotNull();
            assertThat(response.isDefault()).isTrue();

            ArgumentCaptor<Address> captor = ArgumentCaptor.forClass(Address.class);
            verify(addressRepository).save(captor.capture());
            assertThat(captor.getValue().isDefaultAddress()).isTrue();
            verify(addressRepository, never()).resetDefaultAddressByUserId(any());
        }

        @Test
        @DisplayName("Should update fields normally when address remains non-default")
        void updateAddress_WhenNonDefaultRemainsNonDefault_ShouldUpdateFieldsWithoutChangingDefault() {
            // Arrange
            existingAddress.setDefaultAddress(false);
            AddressRequest nonDefaultRequest = new AddressRequest(
                    "Nhà riêng sửa",
                    "Hồ Gia Bảo",
                    "+84901234567",
                    "123 Nguyễn Huệ",
                    "Phường Bến Nghé",
                    "Quận 1",
                    "TP.HCM",
                    null,
                    false
            );

            when(addressRepository.findByIdAndUserId(addrId, userId))
                    .thenReturn(Optional.of(existingAddress));
            when(addressRepository.save(any(Address.class))).thenAnswer(invocation -> invocation.getArgument(0));

            // Act
            AddressResponse response = addressService.updateAddress(userId, addrId, nonDefaultRequest);

            // Assert
            assertThat(response).isNotNull();
            assertThat(response.label()).isEqualTo("Nhà riêng sửa");
            assertThat(response.isDefault()).isFalse();

            verify(addressRepository, never()).resetDefaultAddressByUserId(any());
        }
    }

    @Nested
    @DisplayName("setDefaultAddress()")
    class SetDefaultAddressTests {

        private UUID addrId;
        private Address sampleAddress;

        @BeforeEach
        void setUpSetDefault() {
            addrId = UUID.randomUUID();
            sampleAddress = Address.builder()
                    .user(sampleUser)
                    .label("Văn phòng")
                    .fullName("Hồ Gia Bảo")
                    .phoneNumber("+84909876543")
                    .streetAddress("456 Lê Lợi")
                    .ward("Phường Bến Thành")
                    .state("Quận 1")
                    .city("TP.HCM")
                    .defaultAddress(false)
                    .build();
            ReflectionTestUtils.setField(sampleAddress, "id", addrId);
            ReflectionTestUtils.setField(sampleAddress, "createdAt", Instant.now());
            ReflectionTestUtils.setField(sampleAddress, "updatedAt", Instant.now());
        }

        @Test
        @DisplayName("Should throw ADDRESS_NOT_FOUND when address does not exist")
        void setDefaultAddress_WhenNotFound_ShouldThrowAppException() {
            // Arrange
            when(addressRepository.findByIdAndUserId(addrId, userId))
                    .thenReturn(Optional.empty());

            // Act & Assert
            assertThatThrownBy(() -> addressService.setDefaultAddress(userId, addrId))
                    .isInstanceOf(AppException.class)
                    .satisfies(ex -> assertThat(((AppException) ex).getErrorCode())
                            .isEqualTo(ErrorCode.ADDRESS_NOT_FOUND));

            verify(addressRepository, never()).resetDefaultAddressByUserId(any());
            verify(addressRepository, never()).save(any());
        }

        @Test
        @DisplayName("Should return immediately when address is already default (idempotent)")
        void setDefaultAddress_WhenAlreadyDefault_ShouldReturnImmediately() {
            // Arrange
            sampleAddress.setDefaultAddress(true);
            when(addressRepository.findByIdAndUserId(addrId, userId))
                    .thenReturn(Optional.of(sampleAddress));

            // Act
            AddressResponse response = addressService.setDefaultAddress(userId, addrId);

            // Assert
            assertThat(response).isNotNull();
            assertThat(response.isDefault()).isTrue();

            verify(addressRepository, never()).resetDefaultAddressByUserId(any());
            verify(addressRepository, never()).save(any());
        }

        @Test
        @DisplayName("Should reset old default and set this address to default when currently non-default")
        void setDefaultAddress_WhenNotDefault_ShouldResetOldAndSetDefault() {
            // Arrange
            sampleAddress.setDefaultAddress(false);
            when(addressRepository.findByIdAndUserId(addrId, userId))
                    .thenReturn(Optional.of(sampleAddress));
            when(addressRepository.save(any(Address.class))).thenAnswer(invocation -> invocation.getArgument(0));

            // Act
            AddressResponse response = addressService.setDefaultAddress(userId, addrId);

            // Assert
            assertThat(response).isNotNull();
            assertThat(response.isDefault()).isTrue();

            verify(addressRepository).resetDefaultAddressByUserId(userId);

            ArgumentCaptor<Address> captor = ArgumentCaptor.forClass(Address.class);
            verify(addressRepository).save(captor.capture());
            assertThat(captor.getValue().isDefaultAddress()).isTrue();
        }
    }

    @Nested
    @DisplayName("deleteAddress()")
    class DeleteAddressTests {

        private UUID addrId;
        private Address sampleAddress;

        @BeforeEach
        void setUpDelete() {
            addrId = UUID.randomUUID();
            sampleAddress = Address.builder()
                    .user(sampleUser)
                    .label("Văn phòng")
                    .fullName("Hồ Gia Bảo")
                    .phoneNumber("+84909876543")
                    .streetAddress("456 Lê Lợi")
                    .ward("Phường Bến Thành")
                    .state("Quận 1")
                    .city("TP.HCM")
                    .defaultAddress(false)
                    .build();
            ReflectionTestUtils.setField(sampleAddress, "id", addrId);
        }

        @Test
        @DisplayName("Should throw ADDRESS_NOT_FOUND when address does not exist")
        void deleteAddress_WhenNotFound_ShouldThrowAppException() {
            // Arrange
            when(addressRepository.findByIdAndUserId(addrId, userId))
                    .thenReturn(Optional.empty());

            // Act & Assert
            assertThatThrownBy(() -> addressService.deleteAddress(userId, addrId))
                    .isInstanceOf(AppException.class)
                    .satisfies(ex -> assertThat(((AppException) ex).getErrorCode())
                            .isEqualTo(ErrorCode.ADDRESS_NOT_FOUND));

            verify(addressRepository, never()).delete(any());
        }

        @Test
        @DisplayName("Should delete directly without promoting another when address is not default")
        void deleteAddress_WhenNotDefault_ShouldDeleteDirectlyWithoutPromoting() {
            // Arrange
            sampleAddress.setDefaultAddress(false);
            when(addressRepository.findByIdAndUserId(addrId, userId))
                    .thenReturn(Optional.of(sampleAddress));

            // Act
            addressService.deleteAddress(userId, addrId);

            // Assert
            verify(addressRepository).delete(sampleAddress);
            verify(addressRepository).flush();
            verify(addressRepository, never()).findFirstByUserIdOrderByCreatedAtDesc(any());
        }

        @Test
        @DisplayName("Should promote another address when deleted address was default and other address exists")
        void deleteAddress_WhenDefaultAndOtherAddressExists_ShouldPromoteOtherAddress() {
            // Arrange
            sampleAddress.setDefaultAddress(true);
            Address nextAddress = Address.builder()
                    .user(sampleUser)
                    .label("Nhà riêng")
                    .defaultAddress(false)
                    .build();
            ReflectionTestUtils.setField(nextAddress, "id", UUID.randomUUID());

            when(addressRepository.findByIdAndUserId(addrId, userId))
                    .thenReturn(Optional.of(sampleAddress));
            when(addressRepository.findFirstByUserIdOrderByCreatedAtDesc(userId))
                    .thenReturn(Optional.of(nextAddress));

            // Act
            addressService.deleteAddress(userId, addrId);

            // Assert
            verify(addressRepository).delete(sampleAddress);
            verify(addressRepository).flush();
            verify(addressRepository).findFirstByUserIdOrderByCreatedAtDesc(userId);

            ArgumentCaptor<Address> captor = ArgumentCaptor.forClass(Address.class);
            verify(addressRepository).save(captor.capture());
            assertThat(captor.getValue().isDefaultAddress()).isTrue();
        }

        @Test
        @DisplayName("Should delete cleanly when deleted address was default and no other address exists")
        void deleteAddress_WhenDefaultAndNoOtherAddress_ShouldDeleteWithoutPromoting() {
            // Arrange
            sampleAddress.setDefaultAddress(true);
            when(addressRepository.findByIdAndUserId(addrId, userId))
                    .thenReturn(Optional.of(sampleAddress));
            when(addressRepository.findFirstByUserIdOrderByCreatedAtDesc(userId))
                    .thenReturn(Optional.empty());

            // Act
            addressService.deleteAddress(userId, addrId);

            // Assert
            verify(addressRepository).delete(sampleAddress);
            verify(addressRepository).flush();
            verify(addressRepository).findFirstByUserIdOrderByCreatedAtDesc(userId);
            verify(addressRepository, never()).save(any());
        }
    }
}
