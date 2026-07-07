package com.platform.ruleengine.internal;

import com.platform.ruleengine.api.RuleCatalogService;
import com.platform.ruleengine.api.RuleDto;
import com.platform.ruleengine.api.RuleSetVersionDto;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Component
class RuleSeeder {

    private final RuleRepository ruleRepository;
    private final RuleCatalogService catalogService;

    RuleSeeder(RuleRepository ruleRepository, RuleCatalogService catalogService) {
        this.ruleRepository = ruleRepository;
        this.catalogService = catalogService;
    }

    @EventListener(ApplicationReadyEvent.class)
    @Transactional
    public void seedInitialRules() {
        if (ruleRepository.count() > 0) {
            return;
        }

        List<UUID> seededRuleIds = new ArrayList<>();

        RuleDto ebitda = new RuleDto(
                null,
                "ELIG-EBITDA-01",
                "BOTH",
                "ELIGIBILITY",
                "BLOCKING",
                LocalDate.of(2025, 4, 1),
                null,
                "ICDR Chapter IX (as amended); SEBI notification 2025",
                "Issuer must have operating profit (EBITDA) of at least INR 1 crore in at least 2 of the 3 preceding financial years.",
                "{\">=\": [ {\"var\": \"computed:ebitda_years_at_least[amount=10000000,window=3]\"}, 2 ]}",
                100,
                "PROFESSIONAL_CERTIFIED",
                null
        );
        seededRuleIds.add(catalogService.createRule(ebitda).id());

        RuleDto ofs = new RuleDto(
                null,
                "STRUCT-OFS-01",
                "BOTH",
                "STRUCTURE",
                "BLOCKING",
                LocalDate.of(2025, 4, 1),
                null,
                "ICDR Chapter IX (as amended); SEBI notification 2025",
                "Offer-for-sale cannot exceed 20% of total issue size; no selling shareholder may sell more than 50% of their pre-issue holding.",
                "{\"and\": [ {\"<=\": [ {\"var\": \"computed:ofs_fraction_of_issue\"}, 0.20 ]}, {\"<=\": [ {\"var\": \"computed:max_selling_shareholder_sale_fraction\"}, 0.50 ]} ]}",
                90,
                "USER_CONFIRMED",
                null
        );
        seededRuleIds.add(catalogService.createRule(ofs).id());

        RuleDto rpt = new RuleDto(
                null,
                "DISC-RPT-MATERIALITY-01",
                "BOTH",
                "DISCLOSURE",
                "WARNING",
                LocalDate.of(2025, 4, 1),
                null,
                "ICDR Schedule VI; Accounting Standard 18 / Ind AS 24",
                "Related party transactions exceeding 10% of annual turnover must be flagged for special risk-factor disclosure.",
                "{\"==\": [ {\"var\": \"fact:RPT.material_threshold_exceeded\"}, true ]}",
                80,
                "USER_CONFIRMED",
                null
        );
        seededRuleIds.add(catalogService.createRule(rpt).id());

        RuleSetVersionDto draftSet = catalogService.createRuleSetVersion(
                "SEBI ICDR 2025 SME Pilot Set",
                "BOTH",
                LocalDate.of(2025, 4, 1),
                seededRuleIds
        );
        catalogService.publishRuleSetVersion(draftSet.id(), null);
    }
}
