package com.hogiabao7725.barofy.service.impl;

import com.hogiabao7725.barofy.config.properties.S3Properties;
import com.hogiabao7725.barofy.exception.AppException;
import com.hogiabao7725.barofy.exception.ErrorCode;
import com.hogiabao7725.barofy.service.ObjectStorageService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.MediaType;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.util.UriComponentsBuilder;
import software.amazon.awssdk.core.exception.SdkException;
import software.amazon.awssdk.core.sync.RequestBody;
import software.amazon.awssdk.services.s3.S3Client;

import java.io.IOException;
import java.io.InputStream;
import java.util.Locale;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class S3ObjectStorageServiceImpl implements ObjectStorageService {

    private final S3Client s3Client;
    private final S3Properties s3Properties;

    @Override
    public String upload(MultipartFile file, String folder) {
        if (file == null || file.isEmpty()) {
            throw new AppException(ErrorCode.FILE_EMPTY);
        }

        String objectKey = buildObjectKey(file.getOriginalFilename(), folder);

        try (InputStream inputStream = file.getInputStream()) {
            s3Client.putObject(
                    builder -> builder
                            .bucket(s3Properties.bucket())
                            .key(objectKey)
                            .contentType(getContentType(file))
                            .contentLength(file.getSize()),
                    RequestBody.fromInputStream(inputStream, file.getSize())
            );

            return objectKey;
        } catch (IOException | SdkException ex) {
            throw new AppException(ErrorCode.FILE_UPLOAD_FAILED, ex);
        }
    }

    @Override
    public void delete(String objectKey) {
        if (!StringUtils.hasText(objectKey)) {
            return;
        }

        String sanitizedKey = cleanObjectPath(objectKey);

        try {
            s3Client.deleteObject(builder -> builder
                    .bucket(s3Properties.bucket())
                    .key(sanitizedKey)
            );
        } catch (SdkException ex) {
            throw new AppException(ErrorCode.FILE_DELETE_FAILED, ex);
        }
    }

    @Override
    @Async("storageExecutor")
    public void deleteAsync(String objectKey) {
        try {
            delete(objectKey);
            log.info("Cleaned up file from storage: {}", objectKey);
        } catch (Exception ex) {
            log.warn("Failed to clean up file from storage: {}", objectKey, ex);
        }
    }

    @Override
    public String getPublicUrl(String objectKey) {
        if (!StringUtils.hasText(objectKey)) {
            return null;
        }

        String sanitizedKey = cleanObjectPath(objectKey);

        return UriComponentsBuilder
                .fromUri(s3Properties.publicUrl())
                .pathSegment(sanitizedKey.split("/"))
                .build()
                .toUriString();
    }

    private String buildObjectKey(String originalFilename, String folder) {
        String fileName = UUID.randomUUID().toString();
        String extension = StringUtils.getFilenameExtension(originalFilename);

        if (StringUtils.hasText(extension)) {
            fileName += "." + extension.toLowerCase(Locale.ROOT);
        }

        return String.join("/", cleanObjectPath(folder), fileName);
    }

    private String cleanObjectPath(String path) {
        if (!StringUtils.hasText(path)) {
            throw new AppException(ErrorCode.FILE_INVALID_PATH);
        }

        String clean = StringUtils.cleanPath(path.trim());
        clean = StringUtils.trimLeadingCharacter(clean, '/');
        clean = StringUtils.trimTrailingCharacter(clean, '/');

        if (!StringUtils.hasText(clean) || clean.contains("..")) {
            throw new AppException(ErrorCode.FILE_INVALID_PATH);
        }

        return clean;
    }

    private String getContentType(MultipartFile file) {
        return StringUtils.hasText(file.getContentType())
                ? file.getContentType()
                : MediaType.APPLICATION_OCTET_STREAM_VALUE;
    }
}