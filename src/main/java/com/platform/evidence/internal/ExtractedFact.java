package com.platform.evidence.internal;

import com.platform.evidence.api.ExtractedFactDto;
import com.platform.shared.domain.TenantScopedEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;

/**
 * The core fact row — every number, date, or piece of text that enters the platform from any
 * source channel. Each fact is uniquely positioned by its logical identity:
 * {@code (filing_id, entity_type, entity_ref, field_name)}.
 *
 * <p>Verification status follows the state machine defined in design §5:
 * EXTRACTED → USER_CONFIRMED → CROSS_VALIDATED → PROFESSIONAL_CERTIFIED, with
 * FLAGGED_INCONSISTENT as an overlay and INVALIDATED as a terminal state.
 */
@Entity
@Table(name = "extracted_fact")
class ExtractedFact extends TenantScopedEntity {

    @Column(name = "filing_id", nullable = false, updatable = false)
    private UUID filingId;

    @Column(name = "entity_type", nullable = false, length = 64)
    private String entityType;

    @Column(name = "entity_ref", nullable = false, length = 256)
    private String entityRef;

    @Column(name = "field_name", nullable = false, length = 128)
    private String fieldName;

    @Column(name = "value_json", columnDefinition = "jsonb")
    private String valueJson;

    @Column(name = "value_numeric", precision = 30, scale = 6)
    private BigDecimal valueNumeric;

    @Column(name = "value_date")
    private LocalDate valueDate;

    @Column(name = "value_text", columnDefinition = "text")
    private String valueText;

    @Column(name = "unit", length = 32)
    private String unit;

    @Column(name = "source_document_id")
    private UUID sourceDocumentId;

    @Column(name = "source_channel", nullable = false, length = 32)
    private String sourceChannel;

    @Column(name = "page_number")
    private Integer pageNumber;

    @Column(name = "bounding_box", columnDefinition = "jsonb")
    private String boundingBox;

    @Column(name = "extraction_method", length = 128)
    private String extractionMethod;

    @Column(name = "extraction_schema_version")
    private Integer extractionSchemaVersion;

    @Column(name = "confidence", precision = 5, scale = 4)
    private BigDecimal confidence;

    @Column(name = "verification_status", nullable = false, length = 32)
    private String verificationStatus;

    @Column(name = "inconsistency_flag", nullable = false)
    private boolean inconsistencyFlag;

    @Column(name = "deleted_at")
    private Instant deletedAt;

    protected ExtractedFact() {
    }

    ExtractedFact(UUID organizationId, UUID filingId, String entityType, String entityRef,
                  String fieldName, String valueJson, BigDecimal valueNumeric, LocalDate valueDate,
                  String valueText, String unit, UUID sourceDocumentId, String sourceChannel,
                  Integer pageNumber, String boundingBox, String extractionMethod,
                  Integer extractionSchemaVersion, BigDecimal confidence) {
        super(organizationId);
        this.filingId = filingId;
        this.entityType = entityType;
        this.entityRef = entityRef;
        this.fieldName = fieldName;
        this.valueJson = valueJson;
        this.valueNumeric = valueNumeric;
        this.valueDate = valueDate;
        this.valueText = valueText;
        this.unit = unit;
        this.sourceDocumentId = sourceDocumentId;
        this.sourceChannel = sourceChannel;
        this.pageNumber = pageNumber;
        this.boundingBox = boundingBox;
        this.extractionMethod = extractionMethod;
        this.extractionSchemaVersion = extractionSchemaVersion;
        this.confidence = confidence;
        this.verificationStatus = "EXTRACTED";
        this.inconsistencyFlag = false;
    }

    // ── Accessors ──────────────────────────────────────────────────────────────

    UUID getFilingId() {
        return filingId;
    }

    String getEntityType() {
        return entityType;
    }

    String getEntityRef() {
        return entityRef;
    }

    String getFieldName() {
        return fieldName;
    }

    String getValueJson() {
        return valueJson;
    }

    BigDecimal getValueNumeric() {
        return valueNumeric;
    }

    LocalDate getValueDate() {
        return valueDate;
    }

    String getValueText() {
        return valueText;
    }

    String getUnit() {
        return unit;
    }

    UUID getSourceDocumentId() {
        return sourceDocumentId;
    }

    String getSourceChannel() {
        return sourceChannel;
    }

    Integer getPageNumber() {
        return pageNumber;
    }

    String getBoundingBox() {
        return boundingBox;
    }

    String getExtractionMethod() {
        return extractionMethod;
    }

    Integer getExtractionSchemaVersion() {
        return extractionSchemaVersion;
    }

    BigDecimal getConfidence() {
        return confidence;
    }

    String getVerificationStatus() {
        return verificationStatus;
    }

    boolean isInconsistencyFlag() {
        return inconsistencyFlag;
    }

    Instant getDeletedAt() {
        return deletedAt;
    }

    // ── Mutators ───────────────────────────────────────────────────────────────

    void setVerificationStatus(String verificationStatus) {
        this.verificationStatus = verificationStatus;
    }

    void setInconsistencyFlag(boolean inconsistencyFlag) {
        this.inconsistencyFlag = inconsistencyFlag;
    }

    void setValueJson(String valueJson) {
        this.valueJson = valueJson;
    }

    void setValueNumeric(BigDecimal valueNumeric) {
        this.valueNumeric = valueNumeric;
    }

    void setValueDate(LocalDate valueDate) {
        this.valueDate = valueDate;
    }

    void setValueText(String valueText) {
        this.valueText = valueText;
    }

    void softDelete() {
        this.deletedAt = Instant.now();
    }

    // ── Projection ─────────────────────────────────────────────────────────────

    ExtractedFactDto toDto() {
        return new ExtractedFactDto(
                getId(),
                getOrganizationId(),
                filingId,
                entityType,
                entityRef,
                fieldName,
                valueJson,
                valueNumeric,
                valueDate,
                valueText,
                unit,
                sourceDocumentId,
                sourceChannel,
                pageNumber,
                boundingBox,
                extractionMethod,
                confidence,
                verificationStatus,
                inconsistencyFlag,
                getCreatedAt());
    }
}
