package com.platform.review.internal;

import com.platform.audit.api.AuditService;
import com.platform.generation.api.GenerationService;
import com.platform.review.api.ReviewCommentDto;
import com.platform.review.api.ReviewExceptionDto;
import com.platform.review.api.ReviewService;
import com.platform.review.api.SectionApprovalDto;
import com.platform.review.events.ExceptionResolved;
import com.platform.review.events.SectionApproved;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@Transactional
class ReviewServiceImpl implements ReviewService {

    private final ReviewExceptionRepository exceptionRepository;
    private final SectionApprovalRepository approvalRepository;
    private final ReviewCommentRepository commentRepository;
    private final GenerationService generationService;
    private final AuditService auditService;
    private final ApplicationEventPublisher eventPublisher;

    ReviewServiceImpl(ReviewExceptionRepository exceptionRepository,
                      SectionApprovalRepository approvalRepository,
                      ReviewCommentRepository commentRepository,
                      GenerationService generationService,
                      AuditService auditService,
                      ApplicationEventPublisher eventPublisher) {
        this.exceptionRepository = exceptionRepository;
        this.approvalRepository = approvalRepository;
        this.commentRepository = commentRepository;
        this.generationService = generationService;
        this.auditService = auditService;
        this.eventPublisher = eventPublisher;
    }

    @Override
    public ReviewExceptionDto raiseException(UUID organizationId, UUID filingId, String exceptionType,
                                             UUID referenceId, String severity, String title, String description) {
        Optional<ReviewException> existingOpt = exceptionRepository.findByReferenceId(referenceId);
        ReviewException exception;
        if (existingOpt.isPresent() && "OPEN".equals(existingOpt.get().getStatus())) {
            exception = existingOpt.get();
        } else {
            exception = new ReviewException(organizationId, filingId, exceptionType, referenceId,
                    severity, title, description);
            exception = exceptionRepository.save(exception);
            auditService.record(com.platform.audit.api.AuditEntry.created("REVIEW_EXCEPTION", exception.getId(), title));
        }
        return exception.toDto();
    }

    @Override
    public void resolveException(UUID exceptionId, UUID resolvedBy, String resolutionNote) {
        ReviewException exception = exceptionRepository.findById(exceptionId)
                .orElseThrow(() -> new IllegalArgumentException("Exception not found: " + exceptionId));
        if (!"OPEN".equals(exception.getStatus())) {
            return;
        }
        exception.resolve(resolvedBy, resolutionNote);
        exceptionRepository.save(exception);

        auditService.record(com.platform.audit.api.AuditEntry.transition("REVIEW_EXCEPTION", exceptionId, "Resolved exception: " + resolutionNote));

        eventPublisher.publishEvent(new ExceptionResolved(
                exceptionId, exception.getOrganizationId(), exception.getFilingId(),
                exception.getExceptionType(), exception.getReferenceId()
        ));
    }

    @Override
    @Transactional(readOnly = true)
    public List<ReviewExceptionDto> findExceptionsByFiling(UUID filingId, String status) {
        List<ReviewException> list = status != null ?
                exceptionRepository.findByFilingIdAndStatus(filingId, status) :
                exceptionRepository.findByFilingId(filingId);
        return list.stream().map(ReviewException::toDto).collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<ReviewExceptionDto> findExceptionByReference(UUID referenceId) {
        return exceptionRepository.findByReferenceId(referenceId).map(ReviewException::toDto);
    }

    @Override
    public SectionApprovalDto recordApproval(UUID organizationId, UUID filingId, UUID draftSectionId,
                                             UUID sectionVersionId, String role, UUID actorId, String comment) {
        // Enforce Workflow Guard (§10.2): check for open BLOCKING exceptions on filing
        List<ReviewException> openExceptions = exceptionRepository.findByFilingIdAndStatus(filingId, "OPEN");
        boolean hasBlocking = openExceptions.stream()
                .anyMatch(e -> "BLOCKING".equalsIgnoreCase(e.getSeverity()));
        if (hasBlocking) {
            throw new IllegalStateException("Cannot record approval while open BLOCKING exceptions exist on filing: " + filingId);
        }

        SectionApproval approval = new SectionApproval(organizationId, filingId, draftSectionId,
                sectionVersionId, UUID.randomUUID().toString(), role, actorId, comment);
        approval = approvalRepository.save(approval);

        auditService.record(com.platform.audit.api.AuditEntry.created("SECTION_APPROVAL", approval.getId(), approval.getContentHash()));

        if ("MERCHANT_BANKER".equalsIgnoreCase(role)) {
            generationService.updateSectionReviewStatus(draftSectionId, "APPROVED");
            eventPublisher.publishEvent(new SectionApproved(
                    draftSectionId, organizationId, filingId, sectionVersionId, approval.getContentHash(), role
            ));
        } else {
            generationService.updateSectionReviewStatus(draftSectionId, "REVIEWED(" + role + ")");
        }

        return approval.toDto();
    }

    @Override
    @Transactional(readOnly = true)
    public List<SectionApprovalDto> findApprovalsBySection(UUID draftSectionId) {
        return approvalRepository.findByDraftSectionId(draftSectionId).stream()
                .map(SectionApproval::toDto).collect(Collectors.toList());
    }

    @Override
    public ReviewCommentDto addComment(UUID organizationId, UUID filingId, UUID draftSectionId,
                                       UUID factId, UUID authorId, String authorRole,
                                       String content, UUID parentCommentId) {
        ReviewComment comment = new ReviewComment(organizationId, filingId, draftSectionId, factId,
                authorId, authorRole, content, parentCommentId);
        comment = commentRepository.save(comment);

        auditService.record(com.platform.audit.api.AuditEntry.created("REVIEW_COMMENT", comment.getId(), content));

        return comment.toDto();
    }

    @Override
    @Transactional(readOnly = true)
    public List<ReviewCommentDto> findCommentsBySection(UUID draftSectionId) {
        return commentRepository.findByDraftSectionIdOrderByCreatedAtAsc(draftSectionId).stream()
                .map(ReviewComment::toDto).collect(Collectors.toList());
    }
}
