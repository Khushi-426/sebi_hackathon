package com.platform.workflow.internal;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * Seeds the central section-approval chain (§10.2) as workflow definition v1 if none exists. The
 * chain encodes human-authority guards mechanically: only a CA-credentialed user can certify, only a
 * merchant banker can approve and finalize (guardrails G4/G5).
 */
@Component
class WorkflowSeeder {

    private static final Logger log = LoggerFactory.getLogger(WorkflowSeeder.class);
    private static final ObjectMapper MAPPER = new ObjectMapper();
    static final String SECTION_APPROVAL = "SECTION_APPROVAL";

    private final WorkflowDefinitionRepository repository;

    WorkflowSeeder(WorkflowDefinitionRepository repository) {
        this.repository = repository;
    }

    @EventListener(ApplicationReadyEvent.class)
    void seed() {
        if (repository.existsByName(SECTION_APPROVAL)) {
            return;
        }
        WorkflowSpec spec = sectionApprovalSpec();
        try {
            repository.save(new WorkflowDefinition(SECTION_APPROVAL, 1, MAPPER.writeValueAsString(spec)));
            log.info("Seeded workflow definition {} v1", SECTION_APPROVAL);
        } catch (Exception e) {
            log.error("Failed to seed workflow definition {}", SECTION_APPROVAL, e);
        }
    }

    private WorkflowSpec sectionApprovalSpec() {
        List<WorkflowSpec.State> states = List.of(
                new WorkflowSpec.State("DATA_BOUND", false, 72, "WARNING"),
                new WorkflowSpec.State("VERIFICATION_PENDING", false, 24, "WARNING"),
                new WorkflowSpec.State("READY_FOR_REVIEW", false, 48, "WARNING"),
                new WorkflowSpec.State("IN_REVIEW", false, 72, "BLOCKING"),
                new WorkflowSpec.State("CHANGES_REQUESTED", false, 120, "WARNING"),
                new WorkflowSpec.State("CA_CERTIFIED", false, 48, "WARNING"),
                new WorkflowSpec.State("LEGAL_REVIEWED", false, 48, "WARNING"),
                new WorkflowSpec.State("APPROVED", false, 24, "WARNING"),
                new WorkflowSpec.State("FINALIZED", true, 0, null));

        List<WorkflowSpec.Transition> transitions = List.of(
                new WorkflowSpec.Transition("submit_for_verification", "DATA_BOUND", "VERIFICATION_PENDING",
                        "MB_ANALYST", null, "facts_bound_user_confirmed"),
                new WorkflowSpec.Transition("verification_passed", "VERIFICATION_PENDING", "READY_FOR_REVIEW",
                        "SYSTEM", null, null),
                new WorkflowSpec.Transition("begin_review", "READY_FOR_REVIEW", "IN_REVIEW",
                        "MERCHANT_BANKER", null, null),
                new WorkflowSpec.Transition("request_changes", "IN_REVIEW", "CHANGES_REQUESTED",
                        "MERCHANT_BANKER", null, null),
                new WorkflowSpec.Transition("resubmit", "CHANGES_REQUESTED", "DATA_BOUND",
                        "MB_ANALYST", null, null),
                new WorkflowSpec.Transition("certify", "IN_REVIEW", "CA_CERTIFIED",
                        "CA", "CA", "restated_financials_professional_certified"),
                new WorkflowSpec.Transition("legal_review", "CA_CERTIFIED", "LEGAL_REVIEWED",
                        "LEGAL", null, null),
                new WorkflowSpec.Transition("approve", "LEGAL_REVIEWED", "APPROVED",
                        "MERCHANT_BANKER", null, null),
                new WorkflowSpec.Transition("finalize", "APPROVED", "FINALIZED",
                        "MERCHANT_BANKER", null, null));

        return new WorkflowSpec("DATA_BOUND", states, transitions);
    }
}
