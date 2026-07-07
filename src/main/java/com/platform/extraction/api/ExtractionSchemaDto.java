package com.platform.extraction.api;

import java.util.UUID;

/**
 * Immutable projection of an extraction schema definition. The {@code fieldSchema} is the raw
 * JSON Schema string that defines the expected fields for a particular document type — callers
 * may parse it as needed.
 *
 * @param id            schema primary key (UUIDv7)
 * @param docType       document type this schema applies to (e.g. {@code "DRHP"}, {@code "RHP"})
 * @param schemaVersion monotonically increasing version for this doc type
 * @param fieldSchema   JSON Schema string defining extractable fields
 * @param active        whether this schema version is the current one for its doc type
 */
public record ExtractionSchemaDto(
        UUID id,
        String docType,
        int schemaVersion,
        String fieldSchema,
        boolean active) {
}
