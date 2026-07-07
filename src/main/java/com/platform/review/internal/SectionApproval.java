package com.platform.review.internal;

import com.platform.review.api.SectionApprovalDto;
import com.platform.shared.domain.TenantScopedEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "section_approval")
public class SectionApproval extends TenantScopedEntity {

    @Column(name = "filing_id", nullable = false)
    private UUID filingId;

    @Column(name = "draft_section_id", nullable = false)
    private UUID draftSectionId;

    @Column(name = "section_version_id", nullable = false)
    private UUID sectionVersionId;

    @Column(name = "content_hash", nullable = false, length = 64)
    private String contentHash;

    @Column(name = "role", nullable = false, length = 32)
    private String role;

    @Column(name = "status", nullable = false, length = 32)
    private String status;

    @Column(name = "approved_by", nullable = false)
    private UUID approvedBy;

    @Column(name = "approved_at", nullable = false)
    private Instant approvedAt;

    @Column(name = "comment", length = 1024)
    private String comment;

    protected SectionApproval() {}

    public SectionApproval(UUID organizationId, UUID filingId, UUID draftSectionId,
                           UUID sectionVersionId, String contentHash, String role,
                           UUID approvedBy, String comment) {
        setOrganizationId(organizationId);
        this.filingId = filingId;
        this.draftSectionId = draftSectionId;
        this.sectionVersionId = sectionVersionId;
        this.contentHash = contentHash;
        this.role = role;
        this.status = "APPROVED";
        this.approvedBy = approvedBy;
        this.approvedAt = Instant.now();
        this.comment = comment;
    }

    public void markStale() {
        this.status = "STALE";
    }

    public SectionApprovalDto toDto() {
        return new SectionApprovalDto(
                getId(), getOrganizationId(), filingId, draftSectionId, sectionVersionId,
                contentHash, role, status, approvedBy, approvedAt, comment
        );
    }

    public UUID getFilingId() { return filingId; }
    public UUID getDraftSectionId() { return draftSectionId; }
    public UUID getSectionVersionId() { return sectionVersionId; }
    public String getContentHash() { return contentHash; }
    public String getRole() { return role; }
    public String getStatus() { return status; }
    public UUID getApprovedBy() { return approvedBy; }
    public Instant getApprovedAt() { return approvedAt; }
    public String getComment() { return comment; }
}
