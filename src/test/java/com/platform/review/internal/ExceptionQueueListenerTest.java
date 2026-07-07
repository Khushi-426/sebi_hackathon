package com.platform.review.internal;

import com.platform.audit.api.AuditService;
import com.platform.consistency.events.ConsistencyFlagRaised;
import com.platform.generation.events.SectionStale;
import com.platform.review.api.ReviewService;
import com.platform.ruleengine.events.RuleFailed;
import com.platform.verification.events.VerificationFailed;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class ExceptionQueueListenerTest {

    private ReviewService reviewService;
    private SectionApprovalRepository approvalRepository;
    private AuditService auditService;
    private ExceptionQueueListener listener;

    @BeforeEach
    void setUp() {
        reviewService = Mockito.mock(ReviewService.class);
        approvalRepository = Mockito.mock(SectionApprovalRepository.class);
        auditService = Mockito.mock(AuditService.class);
        listener = new ExceptionQueueListener(reviewService, approvalRepository, auditService);
    }

    @Test
    void routesConsistencyFlagRaisedToReviewService() {
        UUID checkId = UUID.randomUUID();
        UUID orgId = UUID.randomUUID();
        UUID filingId = UUID.randomUUID();

        ConsistencyFlagRaised event = new ConsistencyFlagRaised(
                checkId, orgId, filingId, "DEBT_TRIANGULATION", "100", "90", new BigDecimal("10"), "BLOCKING"
        );

        listener.onConsistencyFlagRaised(event);

        verify(reviewService).raiseException(
                eq(orgId), eq(filingId), eq("CONSISTENCY"), eq(checkId), eq("BLOCKING"),
                contains("DEBT_TRIANGULATION"), anyString()
        );
    }

    @Test
    void routesRuleFailedToReviewService() {
        UUID evalId = UUID.randomUUID();
        UUID orgId = UUID.randomUUID();
        UUID filingId = UUID.randomUUID();

        RuleFailed event = new RuleFailed(
                evalId, orgId, filingId, UUID.randomUUID(), "RPT_LIMIT", "BLOCKING", "RPT > 10%"
        );

        listener.onRuleFailed(event);

        verify(reviewService).raiseException(
                eq(orgId), eq(filingId), eq("RULE"), eq(evalId), eq("BLOCKING"),
                contains("RPT_LIMIT"), eq("RPT > 10%")
        );
    }

    @Test
    void routesVerificationFailedToReviewService() {
        UUID runId = UUID.randomUUID();
        UUID orgId = UUID.randomUUID();
        UUID filingId = UUID.randomUUID();
        UUID verId = UUID.randomUUID();

        VerificationFailed event = new VerificationFailed(
                runId, orgId, filingId, verId, 10, 2, "2 claims unverified"
        );

        listener.onVerificationFailed(event);

        verify(reviewService).raiseException(
                eq(orgId), eq(filingId), eq("VERIFICATION"), eq(runId), eq("BLOCKING"),
                contains("G4 verification failed"), eq("2 claims unverified")
        );
    }

    @Test
    void marksSectionApprovalsStaleOnSectionStaleEvent() {
        UUID draftId = UUID.randomUUID();
        UUID orgId = UUID.randomUUID();
        UUID filingId = UUID.randomUUID();
        UUID verId = UUID.randomUUID();
        UUID factId = UUID.randomUUID();

        SectionApproval approval = new SectionApproval(orgId, filingId, draftId, verId, "hash123",
                "MERCHANT_BANKER", UUID.randomUUID(), "Approved initially");
        when(approvalRepository.findByDraftSectionId(draftId)).thenReturn(List.of(approval));

        SectionStale event = new SectionStale(
                draftId, orgId, filingId, "S1", verId, factId, "Fact changed"
        );

        listener.onSectionStale(event);

        assertThat(approval.getStatus()).isEqualTo("STALE");
        verify(approvalRepository).save(approval);
        verify(auditService).record(any(com.platform.audit.api.AuditEntry.class));
    }
}
