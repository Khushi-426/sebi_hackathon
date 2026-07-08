package com.platform.evidence.internal;

import com.platform.evidence.api.FactService;
import com.platform.evidence.api.RecordFactCommand;
import com.platform.issuer.events.QuestionnaireAnswered;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;

/** Questionnaire answers materialize into typed QUESTIONNAIRE facts without coercion (§3.4, §8.3). */
class QuestionnaireFactListenerTest {

    @Test
    void records_each_answer_with_the_right_typed_slot() {
        FactService factService = mock(FactService.class);
        QuestionnaireFactListener listener = new QuestionnaireFactListener(factService);

        UUID org = UUID.randomUUID();
        UUID filing = UUID.randomUUID();
        UUID issuer = UUID.randomUUID();
        QuestionnaireAnswered event = new QuestionnaireAnswered(UUID.randomUUID(), org, filing, issuer, "ISSUER_KYC",
                List.of(
                        new QuestionnaireAnswered.AnsweredFact("ISSUER", "SELF", "employee_count", "NUMERIC", "142"),
                        new QuestionnaireAnswered.AnsweredFact("ISSUER", "SELF", "first_board_meeting_date", "DATE", "2025-04-15"),
                        new QuestionnaireAnswered.AnsweredFact("ISSUER", "SELF", "registered_office", "TEXT", "Pune, MH")));

        listener.on(event);

        ArgumentCaptor<RecordFactCommand> captor = ArgumentCaptor.forClass(RecordFactCommand.class);
        verify(factService, times(3)).record(captor.capture());
        List<RecordFactCommand> recorded = captor.getAllValues();

        assertThat(recorded).allSatisfy(c -> {
            assertThat(c.sourceChannel()).isEqualTo("QUESTIONNAIRE");
            assertThat(c.filingId()).isEqualTo(filing);
            assertThat(c.organizationId()).isEqualTo(org);
        });
        assertThat(recorded.get(0).valueNumeric()).isEqualByComparingTo(new BigDecimal("142"));
        assertThat(recorded.get(1).valueDate()).isEqualTo(LocalDate.of(2025, 4, 15));
        assertThat(recorded.get(2).valueText()).isEqualTo("Pune, MH");
    }

    @Test
    void unparseable_numeric_falls_back_to_text_without_throwing() {
        FactService factService = mock(FactService.class);
        QuestionnaireFactListener listener = new QuestionnaireFactListener(factService);

        QuestionnaireAnswered event = new QuestionnaireAnswered(UUID.randomUUID(), UUID.randomUUID(),
                UUID.randomUUID(), UUID.randomUUID(), "ISSUER_KYC",
                List.of(new QuestionnaireAnswered.AnsweredFact("ISSUER", "SELF", "employee_count", "NUMERIC", "about 140")));

        listener.on(event);

        ArgumentCaptor<RecordFactCommand> captor = ArgumentCaptor.forClass(RecordFactCommand.class);
        verify(factService).record(captor.capture());
        assertThat(captor.getValue().valueNumeric()).isNull();
        assertThat(captor.getValue().valueText()).isEqualTo("about 140");
    }
}
