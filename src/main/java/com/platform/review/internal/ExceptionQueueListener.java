package com.platform.review.internal;

import com.platform.audit.api.AuditService;
import com.platform.consistency.events.ConsistencyFlagRaised;
import com.platform.consistency.events.ConsistencyFlagResolved;
import com.platform.generation.events.SectionStale;
import com.platform.review.api.ReviewService;
import com.platform.ruleengine.events.RuleFailed;
import com.platform.verification.events.VerificationFailed;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Component
class ExceptionQueueListener {

    private final ReviewService reviewService;
    private final SectionApprovalRepository approvalRepository;
    private final AuditService auditService;

    ExceptionQueueListener(ReviewService reviewService,
                           SectionApprovalRepository approvalRepository,
                           AuditService auditService) {
        this.reviewService = reviewService;
        this.approvalRepository = approvalRepository;
        this.auditService = auditService;
    }

    @EventListener
    @Transactional
    public void onConsistencyFlagRaised(ConsistencyFlagRaised event) {
        reviewService.raiseException(
                event.organizationId(),
                event.filingId(),
                "CONSISTENCY",
                event.checkId(),
                event.severity(),
                "Consistency discrepancy on " + event.checkCode(),
                "Source A (" + event.sourceAValue() + ") vs Source B (" + event.sourceBValue() + "); Delta: " + event.deltaValue()
        );
    }

    @EventListener
    @Transactional
    public void onConsistencyFlagResolved(ConsistencyFlagResolved event) {
        reviewService.findExceptionByReference(event.checkId()).ifPresent(ex -> {
            reviewService.resolveException(ex.id(), event.resolvedBy(), event.explanation());
        });
    }

    @EventListener
    @Transactional
    public void onRuleFailed(RuleFailed event) {
        reviewService.raiseException(
                event.organizationId(),
                event.filingId(),
                "RULE",
                event.evaluationId(),
                event.severity(),
                "Rule evaluation failed: " + event.ruleCode(),
                event.failureReason()
        );
    }

    @EventListener
    @Transactional
    public void onVerificationFailed(VerificationFailed event) {
        reviewService.raiseException(
                event.organizationId(),
                event.filingId(),
                "VERIFICATION",
                event.verificationRunId(),
                "BLOCKING",
                "G4 verification failed on section version " + event.sectionVersionId(),
                event.failureSummary()
        );
    }

    @EventListener
    @Transactional
    public void onSectionStale(SectionStale event) {
        List<SectionApproval> approvals = approvalRepository.findByDraftSectionId(event.draftSectionId());
        for (SectionApproval approval : approvals) {
            if ("APPROVED".equals(approval.getStatus()) || approval.getStatus().startsWith("REVIEWED")) {
                approval.markStale();
                approvalRepository.save(approval);
                auditService.record(com.platform.audit.api.AuditEntry.transition("SECTION_APPROVAL", approval.getId(), "Marked stale due to upstream fact change: " + event.staleFactId() + " (" + event.reason() + ")"));
            }
        }
    }
}
