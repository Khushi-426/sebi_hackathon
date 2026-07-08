package com.platform.document.internal;

import com.platform.auth.api.CurrentPrincipal;
import com.platform.document.api.DocumentService;
import com.platform.document.api.SourceDocumentDto;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.io.InputStream;
import java.security.MessageDigest;
import java.util.HexFormat;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/documents")
class DocumentController {

    private final DocumentService documentService;
    private final S3StorageService s3StorageService;
    private final DocumentProperties properties;

    DocumentController(DocumentService documentService, S3StorageService s3StorageService, DocumentProperties properties) {
        this.documentService = documentService;
        this.s3StorageService = s3StorageService;
        this.properties = properties;
    }

    @Operation(summary = "Upload Document", description = "Uploads a new document to the vault.")
    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    SourceDocumentDto upload(
            @RequestParam UUID organizationId,
            @RequestParam UUID filingId,
            @Parameter(description = "File to upload") @RequestParam("file") MultipartFile file,
            CurrentPrincipal principal) throws Exception {

        if (file.isEmpty()) {
            throw new IllegalArgumentException("File is empty");
        }

        long sizeMb = file.getSize() / (1024 * 1024);
        if (sizeMb > properties.maxUploadSizeMb()) {
            throw new IllegalArgumentException("File size exceeds maximum allowed size of " + properties.maxUploadSizeMb() + " MB");
        }

        String originalFilename = StringUtils.cleanPath(file.getOriginalFilename());
        String extension = StringUtils.getFilenameExtension(originalFilename);
        if (extension == null || !properties.allowedExtensions().contains(extension.toLowerCase())) {
            throw new IllegalArgumentException("File extension not allowed. Allowed extensions: " + properties.allowedExtensions());
        }

        // Compute SHA-256 for deduplication
        MessageDigest digest = MessageDigest.getInstance("SHA-256");
        byte[] hash = digest.digest(file.getBytes());
        String sha256 = HexFormat.of().formatHex(hash);

        if (documentService.isDuplicate(filingId, sha256)) {
            throw new IllegalArgumentException("Duplicate document: a document with SHA-256 " + sha256 + " already exists for filing " + filingId);
        }

        try (InputStream inputStream = file.getInputStream()) {
            String s3Key = s3StorageService.upload(
                    organizationId, filingId, originalFilename, inputStream, file.getSize(), file.getContentType());

            return documentService.upload(
                    organizationId, filingId, originalFilename, s3Key, sha256, "UPLOAD");
        }
    }

    @ExceptionHandler(IllegalArgumentException.class)
    ResponseEntity<String> onBadInput(IllegalArgumentException e) {
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(e.getMessage());
    }
}
