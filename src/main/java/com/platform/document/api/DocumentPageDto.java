package com.platform.document.api;

import java.math.BigDecimal;
import java.util.UUID;

/**
 * Read-only projection of a {@code document_page} row.
 *
 * @param id                UUIDv7 primary key
 * @param sourceDocumentId  parent document
 * @param pageNumber        1-based page index within the document
 * @param rasterizedS3Key   S3 key for the page raster image, {@code null} until rasterized
 * @param ocrTextS3Key      S3 key for OCR text output, {@code null} until OCR completes
 * @param ocrConfidence     OCR engine confidence, {@code null} until OCR completes
 * @param status            page-level lifecycle state (PENDING, RASTERIZED, OCR_COMPLETE, FAILED)
 */
public record DocumentPageDto(
        UUID id,
        UUID sourceDocumentId,
        int pageNumber,
        String rasterizedS3Key,
        String ocrTextS3Key,
        BigDecimal ocrConfidence,
        String status) {
}
