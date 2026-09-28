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
@Constraint(validatedBy = FileSizeValidator.class)
public @interface FileSize {
    long min() default FileValidationConstants.DEFAULT_MIN_FILE_SIZE;

    long max() default FileValidationConstants.MAX_IMAGE_SIZE;

    String message() default "File size must not exceed the allowed limit";

    Class<?>[] groups() default {};

    Class<? extends Payload>[] payload() default {};
}
