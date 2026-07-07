package com.platform.extraction.internal;

import com.platform.shared.domain.TenantScopedEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;

import java.util.UUID;

/**
 * Records a human correction to a field value extracted by the pipeline. Used for the
 * feedback loop (design §8.2): corrections are fed back to improve extraction accuracy
 * over time. Each row is immutable once written — corrections are append-only.
 */
@Entity
@Table(name = "field_correction")
class FieldCorrection extends TenantScopedEntity {

    @Column(name = "extraction_job_id", nullable = false, updatable = false)
    private UUID extractionJobId;

    @Column(name = "field_name", nullable = false, updatable = false, length = 128)
    private String fieldName;

    @Column(name = "original_value", nullable = false, updatable = false, columnDefinition = "jsonb")
    private String originalValue;

    @Column(name = "corrected_value", nullable = false, updatable = false, columnDefinition = "jsonb")
    private String correctedValue;

    @Column(name = "corrected_by", nullable = false, updatable = false)
    private UUID correctedBy;

    @Column(name = "extraction_schema_version", nullable = false, updatable = false)
    private int extractionSchemaVersion;

    @Column(name = "doc_type", nullable = false, updatable = false, length = 64)
    private String docType;

    protected FieldCorrection() {
    }

    FieldCorrection(UUID organizationId, UUID extractionJobId, String fieldName,
                    String originalValue, String correctedValue, UUID correctedBy,
                    int extractionSchemaVersion, String docType) {
        super(organizationId);
        this.extractionJobId = extractionJobId;
        this.fieldName = fieldName;
        this.originalValue = originalValue;
        this.correctedValue = correctedValue;
        this.correctedBy = correctedBy;
        this.extractionSchemaVersion = extractionSchemaVersion;
        this.docType = docType;
    }

    // --- Accessors ---

    UUID getExtractionJobId() {
        return extractionJobId;
    }

    String getFieldName() {
        return fieldName;
    }

    String getOriginalValue() {
        return originalValue;
    }

    String getCorrectedValue() {
        return correctedValue;
    }

    UUID getCorrectedBy() {
        return correctedBy;
    }

    int getExtractionSchemaVersion() {
        return extractionSchemaVersion;
    }

    String getDocType() {
        return docType;
    }
}
