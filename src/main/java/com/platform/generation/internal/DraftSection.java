package com.platform.generation.internal;

import com.platform.generation.api.DraftSectionDto;
import com.platform.shared.domain.TenantScopedEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "draft_section")
public class DraftSection extends TenantScopedEntity {

    @Column(name = "filing_id", nullable = false)
    private UUID filingId;

    @Column(name = "section_code", nullable = false, length = 64)
    private String sectionCode;

    @Column(name = "section_class", nullable = false, length = 16)
    private String sectionClass;

    @Column(name = "current_section_version_id")
    private UUID currentSectionVersionId;

    @Column(name = "review_status", nullable = false, length = 32)
    private String reviewStatus = "DRAFT";

    @Column(name = "generation_method", nullable = false, length = 32)
    private String generationMethod;

    @Column(name = "deleted_at")
    private Instant deletedAt;

    protected DraftSection() {
        // JPA
    }

    public DraftSection(UUID organizationId, UUID filingId, String sectionCode, String sectionClass, String generationMethod) {
        setOrganizationId(organizationId);
        this.filingId = filingId;
        this.sectionCode = sectionCode;
        this.sectionClass = sectionClass;
        this.generationMethod = generationMethod;
        this.reviewStatus = "DRAFT";
    }

    public DraftSectionDto toDto() {
        return new DraftSectionDto(
                getId(),
                getOrganizationId(),
                filingId,
                sectionCode,
                sectionClass,
                currentSectionVersionId,
                reviewStatus,
                generationMethod,
                getCreatedAt(),
                getUpdatedAt()
        );
    }

    public void markGenerated(UUID newVersionId, boolean hasUnverifiedPlaceholders) {
        this.currentSectionVersionId = newVersionId;
        if (hasUnverifiedPlaceholders) {
            this.reviewStatus = "DRAFT"; // Needs human input
        } else {
            this.reviewStatus = "DATA_BOUND";
        }
    }

    public void markStale() {
        if (!"FINALIZED".equals(this.reviewStatus)) {
            this.reviewStatus = "STALE";
        }
    }

    public void softDelete() {
        this.deletedAt = Instant.now();
    }

    public boolean isDeleted() {
        return this.deletedAt != null;
    }

    public UUID getFilingId() {
        return filingId;
    }

    public String getSectionCode() {
        return sectionCode;
    }

    public String getSectionClass() {
        return sectionClass;
    }

    public UUID getCurrentSectionVersionId() {
        return currentSectionVersionId;
    }

    public String getReviewStatus() {
        return reviewStatus;
    }

    public void setReviewStatus(String reviewStatus) {
        this.reviewStatus = reviewStatus;
    }

    public String getGenerationMethod() {
        return generationMethod;
    }

    public Instant getDeletedAt() {
        return deletedAt;
    }
}
