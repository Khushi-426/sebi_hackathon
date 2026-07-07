package com.platform.generation.api;

import java.math.BigDecimal;
import java.util.UUID;

/**
 * UI Evidence Pointer contract (§5.3, §9).
 * Maps a bound fact in a generated section to its exact document coordinates,
 * enabling frontend PDF viewers to highlight bounding boxes on hover or click.
 */
public record EvidenceMappingDto(
        UUID factId,
        String entityType,
        String entityRef,
        String fieldName,
        String valueText,
        BigDecimal valueNumeric,
        String unit,
        UUID sourceDocumentId,
        Integer pageNumber,
        String boundingBox,
        String sourceChannel,
        String verificationStatus
) {
}
