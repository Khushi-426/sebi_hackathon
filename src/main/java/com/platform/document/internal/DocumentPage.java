package com.platform.document.internal;

import com.platform.document.api.DocumentPageDto;
import com.platform.shared.domain.BaseEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;

import java.math.BigDecimal;
import java.util.UUID;

/**
 * One page of a source document: tracks rasterisation, OCR text, and OCR confidence.
 * A {@code document_page} row is created by the rasterisation pipeline and updated as OCR
 * completes.
 */
@Entity
@Table(name = "document_page")
class DocumentPage extends BaseEntity {

    static final String STATUS_PENDING = "PENDING";
    static final String STATUS_RASTERIZED = "RASTERIZED";
    static final String STATUS_OCR_COMPLETE = "OCR_COMPLETE";
    static final String STATUS_FAILED = "FAILED";

    @Column(name = "source_document_id", nullable = false, updatable = false)
    private UUID sourceDocumentId;

    @Column(name = "page_number", nullable = false)
    private int pageNumber;

    @Column(name = "rasterized_s3_key", length = 1024)
    private String rasterizedS3Key;

    @Column(name = "ocr_text_s3_key", length = 1024)
    private String ocrTextS3Key;

    @Column(name = "ocr_confidence", precision = 4, scale = 3)
    private BigDecimal ocrConfidence;

    @Column(name = "status", nullable = false, length = 32)
    private String status;

    protected DocumentPage() {
    }

    DocumentPage(UUID sourceDocumentId, int pageNumber) {
        this.sourceDocumentId = sourceDocumentId;
        this.pageNumber = pageNumber;
        this.status = STATUS_PENDING;
    }

    // ---- Getters ----

    UUID getSourceDocumentId() {
        return sourceDocumentId;
    }

    int getPageNumber() {
        return pageNumber;
    }

    String getRasterizedS3Key() {
        return rasterizedS3Key;
    }

    String getOcrTextS3Key() {
        return ocrTextS3Key;
    }

    BigDecimal getOcrConfidence() {
        return ocrConfidence;
    }

    String getStatus() {
        return status;
    }

    // ---- Projection ----

    DocumentPageDto toDto() {
        return new DocumentPageDto(
                getId(),
                sourceDocumentId,
                pageNumber,
                rasterizedS3Key,
                ocrTextS3Key,
                ocrConfidence,
                status);
    }
}
