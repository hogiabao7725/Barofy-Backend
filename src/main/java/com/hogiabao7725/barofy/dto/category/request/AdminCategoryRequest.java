package com.hogiabao7725.barofy.dto.category.request;

import com.hogiabao7725.barofy.util.StringNormalizer;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record AdminCategoryRequest(
        @NotBlank(message = "Category name must not be blank")
        @Size(min = 2, max = 100, message = "Category name must be between {min} and {max} characters")
        String name,

        @Size(max = 255, message = "Image key must not exceed {max} characters")
        String imageKey,

        @Size(max = 500, message = "Description must not exceed {max} characters")
        String description,

        boolean isActive
) {
        public AdminCategoryRequest {
                name = StringNormalizer.trimToNull(name);
                imageKey = StringNormalizer.trimToNull(imageKey);
                description = StringNormalizer.trimToNull(description);
        }
}
