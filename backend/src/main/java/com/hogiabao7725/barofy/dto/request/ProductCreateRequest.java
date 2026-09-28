package com.hogiabao7725.barofy.dto.request;

import com.hogiabao7725.barofy.util.StringNormalizer;
import com.hogiabao7725.barofy.validation.file.AllowedFileTypes;
import com.hogiabao7725.barofy.validation.file.FileSize;
import jakarta.validation.constraints.*;
import org.springframework.web.multipart.MultipartFile;

import java.math.BigDecimal;
import java.util.List;

public record ProductCreateRequest(
        @NotBlank(message = "Product name must not be blank")
        String name,

        @NotBlank(message = "Description must not be blank")
        String description,

        @NotNull(message = "Price must not be null")
        @DecimalMin(value = "0.0", message = "Price must be greater than or equal to 0")
        BigDecimal price,

        @NotNull(message = "Stock must not be null")
        @Min(value = 0, message = "Stock must be greater than or equal to 0")
        Integer stock,

        @NotBlank(message = "Category must not be blank")
        String category,

        @NotEmpty(message = "Product images must not be empty")
        @Size(max = 3, message = "Maximum 3 images allowed")
        List<
                @NotNull(message = "Image file must not be null")
                @AllowedFileTypes
                @FileSize
                MultipartFile
        > images
) {
    public ProductCreateRequest {
        name = StringNormalizer.trimToNull(name);
        description = StringNormalizer.trimToNull(description);
        category = StringNormalizer.trimToNull(category);
    }
}
