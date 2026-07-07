package com.platform.consistency.internal;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

@Component
class ConsistencySeeder {

    private static final Logger log = LoggerFactory.getLogger(ConsistencySeeder.class);

    private final ComparisonDefinitionRepository repository;

    ConsistencySeeder(ComparisonDefinitionRepository repository) {
        this.repository = repository;
    }

    @EventListener(ApplicationReadyEvent.class)
    @Transactional
    public void seedDefaultDefinitions() {
        if (repository.count() > 0) {
            log.debug("Consistency definitions already seeded; skipping.");
            return;
        }
        log.info("Seeding default SEBI ICDR triangulation definitions...");

        List<ComparisonDefinition> defaults = List.of(
                new ComparisonDefinition(
                        "DEBT_TRIANGULATION",
                        "Claimed Borrowings vs MCA21 Registered Charges",
                        "FINANCIAL_STATEMENT",
                        "MCA21_CHARGES",
                        "PERCENTAGE",
                        new BigDecimal("5.0000"),
                        "BLOCKING"
                ),
                new ComparisonDefinition(
                        "LITIGATION_TRIANGULATION",
                        "Declared Litigation vs ECourts Registry Hits",
                        "QUESTIONNAIRE",
                        "ECOURTS",
                        "EXACT_MATCH",
                        new BigDecimal("0.0000"),
                        "BLOCKING"
                ),
                new ComparisonDefinition(
                        "HEADCOUNT_TRIANGULATION",
                        "Declared Employee Count vs EPFO Active Contributors",
                        "QUESTIONNAIRE",
                        "EPFO",
                        "PERCENTAGE",
                        new BigDecimal("10.0000"),
                        "WARNING"
                ),
                new ComparisonDefinition(
                        "RPT_TRIANGULATION",
                        "Declared Related Party Transactions vs MCA Director Linkages",
                        "FINANCIAL_STATEMENT",
                        "MCA21_DIRECTORS",
                        "EXACT_MATCH",
                        new BigDecimal("0.0000"),
                        "BLOCKING"
                )
        );

        repository.saveAll(defaults);
        log.info("Successfully seeded {} triangulation definitions.", defaults.size());
    }
}
