package com.platform.evidence.internal;

import com.platform.evidence.api.FactService;
import com.platform.evidence.api.RecordFactCommand;
import com.platform.issuer.events.QuestionnaireAnswered;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * Materializes questionnaire answers as facts (§3.4, §5). Each answer becomes an
 * {@code extracted_fact} with {@code source_channel = QUESTIONNAIRE} at status {@code EXTRACTED} —
 * so a questionnaire answer is corroboratable and confirmable evidence like any document-derived fact,
 * not a privileged truth.
 */
@Component
class QuestionnaireFactListener {

    private static final Logger log = LoggerFactory.getLogger(QuestionnaireFactListener.class);
    private static final BigDecimal QUESTIONNAIRE_CONFIDENCE = new BigDecimal("1.00");

    private final FactService factService;

    QuestionnaireFactListener(FactService factService) {
        this.factService = factService;
    }

    @EventListener
    void on(QuestionnaireAnswered event) {
        for (QuestionnaireAnswered.AnsweredFact fact : event.facts()) {
            BigDecimal numeric = null;
            LocalDate date = null;
            try {
                if ("NUMERIC".equalsIgnoreCase(fact.dataType())) {
                    numeric = new BigDecimal(fact.value().trim());
                } else if ("DATE".equalsIgnoreCase(fact.dataType())) {
                    date = LocalDate.parse(fact.value().trim());
                }
            } catch (RuntimeException e) {
                // Never coerce (§8.3): keep the raw text so nothing is lost, and flag for review.
                log.warn("Questionnaire answer '{}' for {}.{} did not parse as {} — storing as text",
                        fact.value(), fact.entityType(), fact.fieldName(), fact.dataType());
            }
            factService.record(new RecordFactCommand(
                    event.organizationId(), event.filingId(),
                    fact.entityType(), fact.entityRef(), fact.fieldName(),
                    "\"" + fact.value().replace("\"", "\\\"") + "\"",
                    numeric, date, fact.value(), null,
                    null, "QUESTIONNAIRE", null, null,
                    "QUESTIONNAIRE", null, QUESTIONNAIRE_CONFIDENCE));
        }
    }
}
