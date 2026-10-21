package com.hogiabao7725.barofy.validation.file;

import jakarta.validation.Constraint;
import jakarta.validation.Payload;

import java.lang.annotation.*;

@Documented
@Target({
        ElementType.FIELD,
        ElementType.PARAMETER,
        ElementType.RECORD_COMPONENT,
        ElementType.TYPE_USE
})
@Retention(RetentionPolicy.RUNTIME)
@Constraint(validatedBy = AllowedFileTypesValidator.class)
public @interface AllowedFileTypes {
    String[] value() default {
            FileValidationConstants.IMAGE_JPEG,
            FileValidationConstants.IMAGE_JPG,
            FileValidationConstants.IMAGE_PNG,
            FileValidationConstants.IMAGE_WEBP
    };

    String message() default "File type is not supported";

    Class<?>[] groups() default {};

    Class<? extends Payload>[] payload() default {};
}