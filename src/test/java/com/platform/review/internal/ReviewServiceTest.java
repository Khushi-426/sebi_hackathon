package com.platform.review.internal;

import com.platform.audit.api.AuditService;
import com.platform.generation.api.GenerationService;
import com.platform.review.api.ReviewExceptionDto;
import com.platform.review.api.SectionApprovalDto;
import com.platform.review.events.ExceptionResolved;
import com.platform.review.events.SectionApproved;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.context.ApplicationEventPublisher;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class ReviewServiceTest {

    private ReviewExceptionRepository exceptionRepository;
    private SectionApprovalRepository approvalRepository;
    private ReviewCommentRepository commentRepository;
    private GenerationService generationService;
    private AuditService auditService;
    private ApplicationEventPublisher eventPublisher;
    private ReviewServiceImpl reviewService;

    @BeforeEach
    void setUp() {
        exceptionRepository = Mockito.mock(ReviewExceptionRepository.class);
        approvalRepository = Mockito.mock(SectionApprovalRepository.class);
        commentRepository = Mockito.mock(ReviewCommentRepository.class);
        generationService = Mockito.mock(GenerationService.class);
        auditService = Mockito.mock(AuditService.class);
        eventPublisher = Mockito.mock(ApplicationEventPublisher.class);

        reviewService = new ReviewServiceImpl(
                exceptionRepository, approvalRepository, commentRepository,
                generationService, auditService, eventPublisher
        );
    }

    @Test
    void raisesNewReviewException() {
        UUID orgId = UUID.randomUUID();
        UUID filingId = UUID.randomUUID();
        UUID refId = UUID.randomUUID();

        when(exceptionRepository.findByReferenceId(refId)).thenReturn(Optional.empty());
        when(exceptionRepository.save(any(ReviewException.class))).thenAnswer(inv -> inv.getArgument(0));

        ReviewExceptionDto dto = reviewService.raiseException(
                orgId, filingId, "CONSISTENCY", refId, "BLOCKING", "Test Exception", "Description"
        );

        assertThat(dto.exceptionType()).isEqualTo("CONSISTENCY");
        assertThat(dto.status()).isEqualTo("OPEN");
        verify(auditService).record(any(com.platform.audit.api.AuditEntry.class));
    }

    @Test
    void resolvesExceptionAndPublishesEvent() {
        UUID exId = UUID.randomUUID();
        UUID orgId = UUID.randomUUID();
        UUID filingId = UUID.randomUUID();
        UUID refId = UUID.randomUUID();
        UUID actorId = UUID.randomUUID();

        ReviewException ex = new ReviewException(orgId, filingId, "RULE", refId, "BLOCKING", "Rule Breach", "Desc");
        when(exceptionRepository.findById(exId)).thenReturn(Optional.of(ex));

        reviewService.resolveException(exId, actorId, "Fixed rule");

        assertThat(ex.getStatus()).isEqualTo("RESOLVED");
        verify(exceptionRepository).save(ex);
        verify(eventPublisher).publishEvent(any(ExceptionResolved.class));
    }

    @Test
    void blocksSectionApprovalWhenOpenBlockingExceptionsExist() {
        UUID orgId = UUID.randomUUID();
        UUID filingId = UUID.randomUUID();
        UUID draftId = UUID.randomUUID();
        UUID verId = UUID.randomUUID();
        UUID actorId = UUID.randomUUID();

        ReviewException blockingEx = new ReviewException(orgId, filingId, "VERIFICATION", UUID.randomUUID(),
                "BLOCKING", "Verification failed", "Claims unverified");
        when(exceptionRepository.findByFilingIdAndStatus(filingId, "OPEN")).thenReturn(List.of(blockingEx));

        assertThatThrownBy(() -> reviewService.recordApproval(
                orgId, filingId, draftId, verId, "MERCHANT_BANKER", actorId, "Approving"
        )).isInstanceOf(IllegalStateException.class)
          .hasMessageContaining("open BLOCKING exceptions exist");
    }

    @Test
    void recordsApprovalWhenNoBlockingExceptionsExist() {
        UUID orgId = UUID.randomUUID();
        UUID filingId = UUID.randomUUID();
        UUID draftId = UUID.randomUUID();
        UUID verId = UUID.randomUUID();
        UUID actorId = UUID.randomUUID();

        when(exceptionRepository.findByFilingIdAndStatus(filingId, "OPEN")).thenReturn(List.of());
        when(approvalRepository.save(any(SectionApproval.class))).thenAnswer(inv -> inv.getArgument(0));

        SectionApprovalDto dto = reviewService.recordApproval(
                orgId, filingId, draftId, verId, "MERCHANT_BANKER", actorId, "All good"
        );

        assertThat(dto.status()).isEqualTo("APPROVED");
        verify(generationService).updateSectionReviewStatus(draftId, "APPROVED");
        verify(eventPublisher).publishEvent(any(SectionApproved.class));
    }
}
