package com.hogiabao7725.barofy.dto.upload.request;

import com.hogiabao7725.barofy.util.StringNormalizer;
import com.hogiabao7725.barofy.validation.file.AllowedFileTypes;
import com.hogiabao7725.barofy.validation.file.FileSize;
import jakarta.validation.constraints.NotNull;
import org.springframework.web.multipart.MultipartFile;

public record AdminUploadRequest(
        @NotNull(message = "File is required")
        @FileSize
        @AllowedFileTypes
        MultipartFile file,

        String folder
) {
    public AdminUploadRequest {
        folder = StringNormalizer.trimToNull(folder);
        if (folder == null) {
            folder = "default";
        }
    }
}
