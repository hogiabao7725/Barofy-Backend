package com.hogiabao7725.barofy.config.properties;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

import java.net.URI;

@ConfigurationProperties(prefix = "app.s3")
@Validated
public record S3Properties(
        @NotNull(message = "S3 endpoint must not be null")
        URI endpoint,

        @NotBlank(message = "S3 bucket must not be blank")
        String bucket,

        @NotBlank(message = "S3 region must not be blank")
        String region,

        @NotBlank(message = "S3 access key must not be blank")
        String accessKey,

        @NotBlank(message = "S3 secret key must not be blank")
        String secretKey,

        @NotNull(message = "S3 public URL must not be null")
        URI publicUrl
) { }
