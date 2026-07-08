package com.platform.issuer.events;

import com.platform.shared.event.DomainEvent;

import java.util.List;
import java.util.UUID;

/**
 * Published when a questionnaire is submitted (§3.4). The evidence module consumes this and
 * materializes each {@link AnsweredFact} as an {@code extracted_fact} with
 * {@code source_channel = QUESTIONNAIRE}.
 */
public record QuestionnaireAnswered(
        UUID responseId,
        UUID organizationId,
        UUID filingId,
        UUID issuerId,
        String definitionCode,
        List<AnsweredFact> facts) implements DomainEvent {

    @Override
    public String eventType() {
        return "issuer.questionnaire_answered";
    }

    /** One answer resolved to its logical fact position, ready to record. */
    public record AnsweredFact(
            String entityType,
            String entityRef,
            String fieldName,
            String dataType,
            String value) {
    }
}
