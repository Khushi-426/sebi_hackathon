package com.platform.issuer.internal;

import com.platform.issuer.api.QuestionDto;
import com.platform.shared.tenant.TenantContext;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

import java.util.List;

/** Seeds a baseline issuer due-diligence questionnaire (§3.4) if none exists. */
@Component
class QuestionnaireSeeder {

    private static final Logger log = LoggerFactory.getLogger(QuestionnaireSeeder.class);
    static final String ISSUER_KYC = "ISSUER_KYC";

    private final QuestionnaireDefinitionRepository repository;
    private final QuestionnaireServiceImpl service;

    QuestionnaireSeeder(QuestionnaireDefinitionRepository repository, QuestionnaireServiceImpl service) {
        this.repository = repository;
        this.service = service;
    }

    @EventListener(ApplicationReadyEvent.class)
    void seed() {
        if (repository.existsByCode(ISSUER_KYC)) {
            return;
        }
        TenantContext.setSystem();
        try {
            List<QuestionDto> questions = List.of(
                    new QuestionDto("q_registered_office", "Registered office address",
                            "ISSUER", "SELF", "registered_office", "TEXT"),
                    new QuestionDto("q_employee_count", "Total permanent employees as of the latest stub period",
                            "ISSUER", "SELF", "employee_count", "NUMERIC"),
                    new QuestionDto("q_board_strength", "Number of directors on the board",
                            "ISSUER", "SELF", "board_strength", "NUMERIC"),
                    new QuestionDto("q_first_board_meeting", "Date of the first board meeting in the current FY",
                            "ISSUER", "SELF", "first_board_meeting_date", "DATE"));
            service.createDefinition(ISSUER_KYC, "Issuer KYC & Due Diligence", questions);
            log.info("Seeded questionnaire definition {}", ISSUER_KYC);
        } finally {
            TenantContext.clear();
        }
    }
}
