package com.platform.document.internal;

import org.springframework.stereotype.Service;
import software.amazon.awssdk.core.sync.RequestBody;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.model.PutObjectRequest;

import java.io.InputStream;
import java.util.UUID;

@Service
class S3StorageService {

    private final S3Client s3Client;
    private final DocumentProperties properties;

    S3StorageService(S3Client s3Client, DocumentProperties properties) {
        this.s3Client = s3Client;
        this.properties = properties;
    }

    /**
     * Uploads a file to S3/MinIO and returns the generated object key.
     */
    public String upload(UUID organizationId, UUID filingId, String originalFilename, InputStream content, long contentLength, String contentType) {
        String extension = "";
        int i = originalFilename.lastIndexOf('.');
        if (i > 0) {
            extension = originalFilename.substring(i);
        }

        String key = organizationId.toString() + "/" + filingId.toString() + "/" + UUID.randomUUID() + extension;

        s3Client.putObject(PutObjectRequest.builder()
                .bucket(properties.s3().bucket())
                .key(key)
                .contentType(contentType)
                .build(), RequestBody.fromInputStream(content, contentLength));

        return key;
    }
}
