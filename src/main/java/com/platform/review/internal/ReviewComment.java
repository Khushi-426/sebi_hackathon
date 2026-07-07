package com.platform.review.internal;

import com.platform.review.api.ReviewCommentDto;
import com.platform.shared.domain.TenantScopedEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "review_comment")
public class ReviewComment extends TenantScopedEntity {

    @Column(name = "filing_id", nullable = false)
    private UUID filingId;

    @Column(name = "draft_section_id", nullable = false)
    private UUID draftSectionId;

    @Column(name = "fact_id")
    private UUID factId;

    @Column(name = "author_id", nullable = false)
    private UUID authorId;

    @Column(name = "author_role", nullable = false, length = 32)
    private String authorRole;

    @Column(name = "content", nullable = false, length = 2048)
    private String content;

    @Column(name = "resolved", nullable = false)
    private boolean resolved = false;

    @Column(name = "parent_comment_id")
    private UUID parentCommentId;

    protected ReviewComment() {}

    public ReviewComment(UUID organizationId, UUID filingId, UUID draftSectionId, UUID factId,
                         UUID authorId, String authorRole, String content, UUID parentCommentId) {
        setOrganizationId(organizationId);
        this.filingId = filingId;
        this.draftSectionId = draftSectionId;
        this.factId = factId;
        this.authorId = authorId;
        this.authorRole = authorRole;
        this.content = content;
        this.parentCommentId = parentCommentId;
        this.resolved = false;
    }

    public void markResolved() {
        this.resolved = true;
    }

    public ReviewCommentDto toDto() {
        return new ReviewCommentDto(
                getId(), getOrganizationId(), filingId, draftSectionId, factId,
                authorId, authorRole, content, resolved, parentCommentId, getCreatedAt()
        );
    }

    public UUID getFilingId() { return filingId; }
    public UUID getDraftSectionId() { return draftSectionId; }
    public UUID getFactId() { return factId; }
    public UUID getAuthorId() { return authorId; }
    public String getAuthorRole() { return authorRole; }
    public String getContent() { return content; }
    public boolean isResolved() { return resolved; }
    public UUID getParentCommentId() { return parentCommentId; }
}
