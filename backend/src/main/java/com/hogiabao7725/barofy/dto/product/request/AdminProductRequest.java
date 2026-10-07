package com.hogiabao7725.barofy.dto.product.request;

import com.hogiabao7725.barofy.util.StringNormalizer;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;
import java.util.List;

public record AdminProductRequest(
        @NotBlank(message = "Product name must not be blank")
        @Size(min = 2, max = 150, message = "Product name must be between 2 and 150 characters")
        String name,

        @NotBlank(message = "Description must not be blank")
        @Size(max = 2000, message = "Description must not exceed 2000 characters")
        String description,

        @NotNull(message = "Price is required")
        @DecimalMin(value = "0", message = "Price must be greater than or equal to 0")
        BigDecimal price,

        @NotNull(message = "Stock is required")
        @Min(value = 0, message = "Stock must be greater than or equal to 0")
        Integer stock,

        @NotBlank(message = "Category ID must not be blank")
        String categoryId,

        @NotEmpty(message = "At least one image is required")
        @Size(max = 5, message = "Maximum 5 images allowed")
        List<String> imageKeys,

        boolean isActive
) {
    public AdminProductRequest {
        name = StringNormalizer.trimToNull(name);
        description = StringNormalizer.trimToNull(description);
        categoryId = StringNormalizer.trimToNull(categoryId);
    }
}
