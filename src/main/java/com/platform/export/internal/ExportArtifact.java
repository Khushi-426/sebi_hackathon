package com.platform.export.internal;

import com.platform.export.api.ExportArtifactDto;
import com.platform.shared.domain.TenantScopedEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;

import java.util.UUID;

@Entity
@Table(name = "export_artifact")
public class ExportArtifact extends TenantScopedEntity {

    @Column(name = "filing_id", nullable = false)
    private UUID filingId;

    @Column(name = "export_job_id", nullable = false)
    private UUID exportJobId;

    @Column(name = "artifact_type", nullable = false, length = 32)
    private String artifactType;

    @Column(name = "filename", nullable = false, length = 256)
    private String filename;

    @Column(name = "s3_key", nullable = false, length = 1024)
    private String s3Key;

    @Column(name = "content_hash", nullable = false, length = 64)
    private String contentHash;

    @Column(name = "summary_json", columnDefinition = "text")
    private String summaryJson;

    protected ExportArtifact() {}

    public ExportArtifact(UUID organizationId, UUID filingId, UUID exportJobId,
                          String artifactType, String filename, String s3Key,
                          String contentHash, String summaryJson) {
        setOrganizationId(organizationId);
        this.filingId = filingId;
        this.exportJobId = exportJobId;
        this.artifactType = artifactType;
        this.filename = filename;
        this.s3Key = s3Key;
        this.contentHash = contentHash;
        this.summaryJson = summaryJson;
    }

    public ExportArtifactDto toDto() {
        return new ExportArtifactDto(
                getId(), getOrganizationId(), filingId, exportJobId, artifactType,
                filename, s3Key, contentHash, summaryJson, getCreatedAt()
        );
    }

    public UUID getFilingId() { return filingId; }
    public UUID getExportJobId() { return exportJobId; }
    public String getArtifactType() { return artifactType; }
    public String getFilename() { return filename; }
    public String getS3Key() { return s3Key; }
    public String getContentHash() { return contentHash; }
    public String getSummaryJson() { return summaryJson; }
}
