package com.platform.export.internal;

import com.platform.export.api.ExportJobDto;
import com.platform.shared.domain.TenantScopedEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "export_job")
public class ExportJob extends TenantScopedEntity {

    @Column(name = "filing_id", nullable = false)
    private UUID filingId;

    @Column(name = "export_type", nullable = false, length = 32)
    private String exportType;

    @Column(name = "status", nullable = false, length = 32)
    private String status;

    @Column(name = "artifact_s3_key", length = 1024)
    private String artifactS3Key;

    @Column(name = "content_hash", length = 64)
    private String contentHash;

    @Column(name = "error_message", length = 2048)
    private String errorMessage;

    protected ExportJob() {}

    public ExportJob(UUID organizationId, UUID filingId, String exportType) {
        setOrganizationId(organizationId);
        this.filingId = filingId;
        this.exportType = exportType;
        this.status = "IN_PROGRESS";
    }

    public void complete(String artifactS3Key, String contentHash) {
        this.status = "COMPLETED";
        this.artifactS3Key = artifactS3Key;
        this.contentHash = contentHash;
    }

    public void fail(String errorMessage) {
        this.status = "FAILED";
        this.errorMessage = errorMessage;
    }

    public ExportJobDto toDto() {
        return new ExportJobDto(
                getId(), getOrganizationId(), filingId, exportType, status,
                artifactS3Key, contentHash, errorMessage, getCreatedAt()
        );
    }

    public UUID getFilingId() { return filingId; }
    public String getExportType() { return exportType; }
    public String getStatus() { return status; }
    public String getArtifactS3Key() { return artifactS3Key; }
    public String getContentHash() { return contentHash; }
    public String getErrorMessage() { return errorMessage; }
}
