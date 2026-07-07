package com.platform.registry.internal;

import com.platform.registry.api.RegistrySnapshotDto;
import com.platform.shared.domain.TenantScopedEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "registry_snapshot")
class RegistrySnapshot extends TenantScopedEntity {

    @Column(name = "filing_id")
    private UUID filingId;

    @Column(name = "issuer_id", nullable = false)
    private UUID issuerId;

    @Column(name = "source", nullable = false, length = 32)
    private String source;

    @Column(name = "pulled_at", nullable = false)
    private Instant pulledAt;

    @Column(name = "payload_s3_key", nullable = false, length = 1024)
    private String payloadS3Key;

    @Column(name = "payload_hash", nullable = false, length = 64)
    private String payloadHash;

    @Column(name = "diff_from_previous", columnDefinition = "jsonb")
    private String diffFromPrevious;

    @Column(name = "status", nullable = false, length = 32)
    private String status;

    @Column(name = "deleted_at")
    private Instant deletedAt;

    protected RegistrySnapshot() {
        // JPA
    }

    RegistrySnapshot(UUID organizationId, UUID filingId, UUID issuerId, String source,
                     Instant pulledAt, String payloadS3Key, String payloadHash,
                     String diffFromPrevious, String status) {
        setOrganizationId(organizationId);
        this.filingId = filingId;
        this.issuerId = issuerId;
        this.source = source;
        this.pulledAt = pulledAt;
        this.payloadS3Key = payloadS3Key;
        this.payloadHash = payloadHash;
        this.diffFromPrevious = diffFromPrevious;
        this.status = status;
    }

    UUID getFilingId() {
        return filingId;
    }

    UUID getIssuerId() {
        return issuerId;
    }

    String getSource() {
        return source;
    }

    Instant getPulledAt() {
        return pulledAt;
    }

    String getPayloadS3Key() {
        return payloadS3Key;
    }

    String getPayloadHash() {
        return payloadHash;
    }

    String getDiffFromPrevious() {
        return diffFromPrevious;
    }

    String getStatus() {
        return status;
    }

    void setStatus(String status) {
        this.status = status;
    }

    Instant getDeletedAt() {
        return deletedAt;
    }

    void setDeletedAt(Instant deletedAt) {
        this.deletedAt = deletedAt;
    }

    RegistrySnapshotDto toDto() {
        return new RegistrySnapshotDto(
                getId(),
                getOrganizationId(),
                filingId,
                issuerId,
                source,
                pulledAt,
                payloadS3Key,
                payloadHash,
                diffFromPrevious,
                status,
                getCreatedAt()
        );
    }
}
