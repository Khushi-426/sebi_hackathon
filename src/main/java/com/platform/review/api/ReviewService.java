package com.platform.review.api;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface ReviewService {

    ReviewExceptionDto raiseException(UUID organizationId, UUID filingId, String exceptionType,
                                      UUID referenceId, String severity, String title, String description);

    void resolveException(UUID exceptionId, UUID resolvedBy, String resolutionNote);

    List<ReviewExceptionDto> findExceptionsByFiling(UUID filingId, String status);

    Optional<ReviewExceptionDto> findExceptionByReference(UUID referenceId);

    SectionApprovalDto recordApproval(UUID organizationId, UUID filingId, UUID draftSectionId,
                                      UUID sectionVersionId, String role, UUID actorId, String comment);

    List<SectionApprovalDto> findApprovalsBySection(UUID draftSectionId);

    ReviewCommentDto addComment(UUID organizationId, UUID filingId, UUID draftSectionId,
                                UUID factId, UUID authorId, String authorRole,
                                String content, UUID parentCommentId);

    List<ReviewCommentDto> findCommentsBySection(UUID draftSectionId);
}
