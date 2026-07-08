package com.platform.document.internal;

import org.springframework.boot.context.properties.ConfigurationProperties;

import java.util.List;

@ConfigurationProperties(prefix = "platform.document")
public record DocumentProperties(
        long maxUploadSizeMb,
        List<String> allowedExtensions,
        S3Properties s3) {

    public record S3Properties(
            String endpoint,
            String accessKey,
            String secretKey,
            String bucket) {
    }
}
