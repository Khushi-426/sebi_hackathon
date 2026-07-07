package com.platform.review.internal;

import com.platform.review.api.ReviewExceptionDto;
import com.platform.shared.domain.TenantScopedEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "review_exception")
public class ReviewException extends TenantScopedEntity {

    @Column(name = "filing_id", nullable = false)
    private UUID filingId;

    @Column(name = "exception_type", nullable = false, length = 32)
    private String exceptionType;

    @Column(name = "reference_id", nullable = false)
    private UUID referenceId;

    @Column(name = "severity", nullable = false, length = 32)
    private String severity;

    @Column(name = "title", nullable = false, length = 256)
    private String title;

    @Column(name = "description", length = 1024)
    private String description;

    @Column(name = "status", nullable = false, length = 32)
    private String status = "OPEN";

    @Column(name = "resolved_by")
    private UUID resolvedBy;

    @Column(name = "resolved_at")
    private Instant resolvedAt;

    @Column(name = "resolution_note", length = 1024)
    private String resolutionNote;

    protected ReviewException() {}

    public ReviewException(UUID organizationId, UUID filingId, String exceptionType, UUID referenceId,
                           String severity, String title, String description) {
        setOrganizationId(organizationId);
        this.filingId = filingId;
        this.exceptionType = exceptionType;
        this.referenceId = referenceId;
        this.severity = severity;
        this.title = title;
        this.description = description;
        this.status = "OPEN";
    }

    public void resolve(UUID resolvedBy, String resolutionNote) {
        this.status = "RESOLVED";
        this.resolvedBy = resolvedBy;
        this.resolvedAt = Instant.now();
        this.resolutionNote = resolutionNote;
    }

    public void dismiss(UUID resolvedBy, String resolutionNote) {
        this.status = "DISMISSED";
        this.resolvedBy = resolvedBy;
        this.resolvedAt = Instant.now();
        this.resolutionNote = resolutionNote;
    }

    public ReviewExceptionDto toDto() {
        return new ReviewExceptionDto(
                getId(), getOrganizationId(), filingId, exceptionType, referenceId,
                severity, title, description, status, resolvedBy, resolvedAt, resolutionNote
        );
    }

    public UUID getFilingId() { return filingId; }
    public String getExceptionType() { return exceptionType; }
    public UUID getReferenceId() { return referenceId; }
    public String getSeverity() { return severity; }
    public String getTitle() { return title; }
    public String getDescription() { return description; }
    public String getStatus() { return status; }
    public UUID getResolvedBy() { return resolvedBy; }
    public Instant getResolvedAt() { return resolvedAt; }
    public String getResolutionNote() { return resolutionNote; }
}
