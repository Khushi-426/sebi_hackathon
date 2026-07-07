package com.platform.extraction.internal;

import com.platform.extraction.api.ExtractionSchemaDto;
import com.platform.shared.domain.BaseEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;

/**
 * Defines the JSON Schema for a particular document type and version. The {@code active} flag
 * marks which version is the current one for its doc type — only one should be active at a time
 * per doc type. The schema drives field validation and confidence gating in the extraction
 * pipeline.
 */
@Entity
@Table(name = "extraction_schema")
class ExtractionSchemaEntity extends BaseEntity {

    @Column(name = "doc_type", nullable = false, length = 64)
    private String docType;

    @Column(name = "schema_version", nullable = false)
    private int schemaVersion;

    @Column(name = "field_schema", nullable = false, columnDefinition = "jsonb")
    private String fieldSchema;

    @Column(name = "active", nullable = false)
    private boolean active;

    protected ExtractionSchemaEntity() {
    }

    ExtractionSchemaEntity(String docType, int schemaVersion, String fieldSchema, boolean active) {
        this.docType = docType;
        this.schemaVersion = schemaVersion;
        this.fieldSchema = fieldSchema;
        this.active = active;
    }

    // --- Accessors ---

    String getDocType() {
        return docType;
    }

    int getSchemaVersion() {
        return schemaVersion;
    }

    String getFieldSchema() {
        return fieldSchema;
    }

    boolean isActive() {
        return active;
    }

    void setActive(boolean active) {
        this.active = active;
    }

    ExtractionSchemaDto toDto() {
        return new ExtractionSchemaDto(
                getId(),
                docType,
                schemaVersion,
                fieldSchema,
                active);
    }
}
