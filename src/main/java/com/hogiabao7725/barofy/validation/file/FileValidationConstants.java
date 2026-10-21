package com.hogiabao7725.barofy.validation.file;

import lombok.experimental.UtilityClass;

import java.util.Set;

@UtilityClass
public class FileValidationConstants {

    public static final long KB = 1024L;
    public static final long MB = 1024L * KB;

    public static final long DEFAULT_MIN_FILE_SIZE = 1L; // 1 byte
    public static final long MAX_IMAGE_SIZE = 5 * MB;

    public static final String IMAGE_JPEG = "image/jpeg";
    public static final String IMAGE_JPG = "image/jpg";
    public static final String IMAGE_PNG = "image/png";
    public static final String IMAGE_WEBP = "image/webp";

    public static final Set<String> ALLOWED_IMAGE_TYPES = Set.of(
            IMAGE_JPEG,
            IMAGE_JPG,
            IMAGE_PNG,
            IMAGE_WEBP
    );
}
