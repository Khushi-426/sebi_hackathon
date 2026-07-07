package com.platform.evidence.api;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;

/**
 * Read-only projection of an {@code extracted_fact} row. Intentionally excludes the
 * optimistic-lock version — consumers should not know or depend on internal row versioning.
 */
public record ExtractedFactDto(
        UUID id,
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
        BigDecimal confidence,
        String verificationStatus,
        boolean inconsistencyFlag,
        Instant createdAt) {
}
