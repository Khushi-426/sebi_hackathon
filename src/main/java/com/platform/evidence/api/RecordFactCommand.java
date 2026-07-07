package com.platform.evidence.api;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

/**
 * Immutable command to record a newly-extracted fact. Every fact must identify its
 * logical position (entity type + entity ref + field name) and at least one typed value
 * slot. Source provenance (document, page, bounding box) allows the UI to highlight the
 * exact origin.
 *
 * @param organizationId         owning tenant
 * @param filingId               filing scope
 * @param entityType             logical entity (e.g. "revenue_item", "director")
 * @param entityRef              entity instance identifier (e.g. "FY2024", "DIN:12345678")
 * @param fieldName              the metric / attribute name
 * @param valueJson              canonical JSON representation of the extracted value
 * @param valueNumeric           typed slot for numeric facts (nullable)
 * @param valueDate              typed slot for date facts (nullable)
 * @param valueText              typed slot for text facts (nullable)
 * @param unit                   unit of measurement (nullable — e.g. "INR_LAKHS", "%")
 * @param sourceDocumentId       pointer to the source_document row (nullable for manual entry)
 * @param sourceChannel          origin channel: DOCUMENT_EXTRACTION, QUESTIONNAIRE, REGISTRY_API, MANUAL
 * @param pageNumber             source page within the document (nullable)
 * @param boundingBox            JSON rectangle for PDF highlight (nullable)
 * @param extractionMethod       ML model or pipeline identifier (nullable)
 * @param extractionSchemaVersion schema version of the extraction model output (nullable)
 * @param confidence             extraction confidence 0.00–1.00 (nullable)
 */
public record RecordFactCommand(
        UUID organizationId,
        UUID filingId,
        String entityType,
        String entityRef,
        String fieldName,
        String valueJson,
        BigDecimal valueNumeric,
        LocalDate valueDate,
        String valueText,
        String unit,
        UUID sourceDocumentId,
        String sourceChannel,
        Integer pageNumber,
        String boundingBox,
        String extractionMethod,
        Integer extractionSchemaVersion,
        BigDecimal confidence) {
}
