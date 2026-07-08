package com.platform.issuer.api;

/**
 * One question in a versioned questionnaire (§3.4). A question maps its answer onto a logical fact
 * position ({@code entityType}, {@code entityRef}, {@code fieldName}) so an answer can be materialized
 * as an {@code extracted_fact} with {@code source_channel = QUESTIONNAIRE}.
 */
public record QuestionDto(
        String code,
        String prompt,
        String entityType,
        String entityRef,
        String fieldName,
        String dataType) {   // TEXT | NUMERIC | DATE
}
