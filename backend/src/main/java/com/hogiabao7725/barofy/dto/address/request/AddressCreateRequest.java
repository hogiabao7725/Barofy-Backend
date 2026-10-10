package com.hogiabao7725.barofy.dto.address.request;

import com.hogiabao7725.barofy.util.StringNormalizer;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record AddressCreateRequest(
        @NotBlank(message = "Label must not be blank")
        @Size(max = 50, message = "Label must not exceed 50 characters")
        String label,

        @NotBlank(message = "Full name must not be blank")
        @Size(max = 100, message = "Full name must not exceed 100 characters")
        String fullName,

        @NotBlank(message = "Phone number must not be blank")
        @Pattern(regexp = "^\\+?[0-9]{9,15}$", message = "Phone number must be between 9 and 15 digits, optionally prefixed with '+'")
        String phoneNumber,

        @NotBlank(message = "Street address must not be blank")
        @Size(max = 255, message = "Street address must not exceed 255 characters")
        String streetAddress,

        @NotBlank(message = "Ward must not be blank")
        @Size(max = 100, message = "Ward must not exceed 100 characters")
        String ward,

        @NotBlank(message = "State/District must not be blank")
        @Size(max = 100, message = "State/District must not exceed 100 characters")
        String state,

        @NotBlank(message = "City must not be blank")
        @Size(max = 100, message = "City must not exceed 100 characters")
        String city,

        @Size(max = 20, message = "Zip code must not exceed 20 characters")
        String zipCode,

        Boolean isDefault
) {
    public AddressCreateRequest {
        label = StringNormalizer.trimToNull(label);
        fullName = StringNormalizer.trimToNull(fullName);
        phoneNumber = StringNormalizer.trimToNull(phoneNumber);
        streetAddress = StringNormalizer.trimToNull(streetAddress);
        ward = StringNormalizer.trimToNull(ward);
        state = StringNormalizer.trimToNull(state);
        city = StringNormalizer.trimToNull(city);
        zipCode = StringNormalizer.trimToNull(zipCode);
        isDefault = isDefault != null && isDefault;
    }
}
