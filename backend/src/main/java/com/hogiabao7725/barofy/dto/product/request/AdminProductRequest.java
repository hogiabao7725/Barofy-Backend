package com.hogiabao7725.barofy.dto.product.request;

import com.hogiabao7725.barofy.util.StringNormalizer;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

public record AdminProductRequest(
        @NotBlank(message = "Product name must not be blank")
        @Size(min = 2, max = 150, message = "Product name must be between {min} and {max} characters")
        String name,

        @NotBlank(message = "Description must not be blank")
        @Size(max = 2000, message = "Description must not exceed {max} characters")
        String description,

        @NotNull(message = "Price is required")
        @DecimalMin(value = "0", message = "Price must be greater than or equal to {value}")
        @Digits(integer = 15, fraction = 0, message = "Price must be a whole number")
        BigDecimal price,

        @NotNull(message = "Stock is required")
        @Min(value = 0, message = "Stock must be greater than or equal to {value}")
        Integer stock,

        @NotNull(message = "Category ID is required")
        UUID categoryId,

        @NotEmpty(message = "At least one image is required")
        @Size(max = 5, message = "Maximum {max} images allowed")
        List<
                @NotBlank(message = "Image key must not be blank")
                @Size(max = 500, message = "Image key must not exceed {max} characters")
                String
        > imageKeys,

        boolean isActive
) {
    public AdminProductRequest {
        name = StringNormalizer.trimToNull(name);
        description = StringNormalizer.trimToNull(description);
        if (imageKeys != null) {
            imageKeys = imageKeys.stream()
                    .map(StringNormalizer::trimToNull)
                    .toList();
        }
    }
}
