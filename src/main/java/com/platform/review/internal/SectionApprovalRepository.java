package com.platform.review.internal;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

interface SectionApprovalRepository extends JpaRepository<SectionApproval, UUID> {
    List<SectionApproval> findByDraftSectionId(UUID draftSectionId);
    List<SectionApproval> findByDraftSectionIdAndStatus(UUID draftSectionId, String status);
    List<SectionApproval> findByFilingIdAndStatus(UUID filingId, String status);
    List<SectionApproval> findBySectionVersionId(UUID sectionVersionId);
}
