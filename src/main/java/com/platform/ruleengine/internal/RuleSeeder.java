package com.platform.ruleengine.internal;

import com.platform.ruleengine.api.RuleCatalogService;
import com.platform.ruleengine.api.RuleDto;
import com.platform.ruleengine.api.RuleSetVersionDto;
import com.platform.shared.tenant.TenantContext;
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
        TenantContext.setSystem();
        try {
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

            RuleDto netWorth = new RuleDto(
                    null,
                    "ELIG-NETWORTH-01",
                    "BOTH",
                    "ELIGIBILITY",
                    "BLOCKING",
                    LocalDate.of(2025, 4, 1),
                    null,
                    "ICDR Chapter IX",
                    "Net tangible assets must be at least INR 3 crores in each of the preceding 3 full financial years.",
                    "{\">=\": [ {\"var\": \"fact:FINANCIAL.net_tangible_assets_inr\"}, 30000000 ]}",
                    100,
                    "PROFESSIONAL_CERTIFIED",
                    null
            );
            seededRuleIds.add(catalogService.createRule(netWorth).id());

            RuleDto rpt = new RuleDto(
                    null,
                    "DISC-RPT-01",
                    "BOTH",
                    "DISCLOSURE",
                    "WARNING",
                    LocalDate.of(2025, 4, 1),
                    null,
                    "ICDR Schedule VI Part A",
                    "Related party transactions exceeding 10% of annual turnover require dedicated risk factor disclosure.",
                    "{\"==\": [ {\"var\": \"fact:RPT.material_threshold_exceeded\"}, true ]}",
                    80,
                    "USER_CONFIRMED",
                    null
            );
            seededRuleIds.add(catalogService.createRule(rpt).id());

            RuleDto trackRecord = new RuleDto(
                    null,
                    "ELIG-TRACK-01",
                    "BOTH",
                    "ELIGIBILITY",
                    "BLOCKING",
                    LocalDate.of(2025, 4, 1),
                    null,
                    "ICDR Chapter IX",
                    "The company must have an operating track record of at least 3 years.",
                    "{\">=\": [ {\"var\": \"fact:COMPANY.track_record_years\"}, 3 ]}",
                    100,
                    "PROFESSIONAL_CERTIFIED",
                    null
            );
            seededRuleIds.add(catalogService.createRule(trackRecord).id());

            RuleDto postIssueCap = new RuleDto(
                    null,
                    "ELIG-CAP-01",
                    "BOTH",
                    "ELIGIBILITY",
                    "BLOCKING",
                    LocalDate.of(2025, 4, 1),
                    null,
                    "ICDR Chapter IX",
                    "Post-issue paid-up capital must not exceed INR 25 crores.",
                    "{\"<=\": [ {\"var\": \"fact:CAPITAL.post_issue_paid_up_capital_inr\"}, 250000000 ]}",
                    100,
                    "PROFESSIONAL_CERTIFIED",
                    null
            );
            seededRuleIds.add(catalogService.createRule(postIssueCap).id());

            RuleDto debarment = new RuleDto(
                    null,
                    "ELIG-DEBAR-01",
                    "BOTH",
                    "ELIGIBILITY",
                    "BLOCKING",
                    LocalDate.of(2025, 4, 1),
                    null,
                    "ICDR Chapter IX",
                    "Promoters and Directors must not be debarred by SEBI.",
                    "{\"==\": [ {\"var\": \"fact:REGISTRY.sebi_debarred\"}, false ]}",
                    100,
                    "SYSTEM_VERIFIED",
                    null
            );
            seededRuleIds.add(catalogService.createRule(debarment).id());

            RuleSetVersionDto draftSet = catalogService.createRuleSetVersion(
                    "SEBI ICDR 2025 SME Pilot Set",
                    "BOTH",
                    LocalDate.of(2025, 4, 1),
                    seededRuleIds
            );
            catalogService.publishRuleSetVersion(draftSet.id(), null);
        } finally {
            TenantContext.clear();
        }
    }
}
