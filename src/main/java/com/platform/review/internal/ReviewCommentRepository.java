package com.platform.review.internal;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

interface ReviewCommentRepository extends JpaRepository<ReviewComment, UUID> {
    List<ReviewComment> findByDraftSectionIdOrderByCreatedAtAsc(UUID draftSectionId);
    List<ReviewComment> findByFactIdOrderByCreatedAtAsc(UUID factId);
}
