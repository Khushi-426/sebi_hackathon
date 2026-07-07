package com.platform.registry.internal;

import com.platform.registry.api.ConsentRecordDto;
import com.platform.shared.domain.TenantScopedEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "consent_record")
class ConsentRecord extends TenantScopedEntity {

    @Column(name = "issuer_id", nullable = false)
    private UUID issuerId;

    @Column(name = "scope", nullable = false, length = 64)
    private String scope;

    @Column(name = "granted_by", nullable = false)
    private UUID grantedBy;

    @Column(name = "granted_at", nullable = false)
    private Instant grantedAt;

    @Column(name = "expires_at", nullable = false)
    private Instant expiresAt;

    @Column(name = "revoked_at")
    private Instant revokedAt;

    @Column(name = "consent_artifact_s3_key", length = 1024)
    private String consentArtifactS3Key;

    @Column(name = "status", nullable = false, length = 32)
    private String status;

    @Column(name = "deleted_at")
    private Instant deletedAt;

    protected ConsentRecord() {
        // JPA
    }

    ConsentRecord(UUID organizationId, UUID issuerId, String scope, UUID grantedBy,
                  Instant grantedAt, Instant expiresAt, String consentArtifactS3Key, String status) {
        setOrganizationId(organizationId);
        this.issuerId = issuerId;
        this.scope = scope;
        this.grantedBy = grantedBy;
        this.grantedAt = grantedAt;
        this.expiresAt = expiresAt;
        this.consentArtifactS3Key = consentArtifactS3Key;
        this.status = status;
    }

    UUID getIssuerId() {
        return issuerId;
    }

    String getScope() {
        return scope;
    }

    UUID getGrantedBy() {
        return grantedBy;
    }

    Instant getGrantedAt() {
        return grantedAt;
    }

    Instant getExpiresAt() {
        return expiresAt;
    }

    Instant getRevokedAt() {
        return revokedAt;
    }

    void setRevokedAt(Instant revokedAt) {
        this.revokedAt = revokedAt;
    }

    String getConsentArtifactS3Key() {
        return consentArtifactS3Key;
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

    ConsentRecordDto toDto() {
        return new ConsentRecordDto(
                getId(),
                getOrganizationId(),
                issuerId,
                scope,
                grantedBy,
                grantedAt,
                expiresAt,
                revokedAt,
                consentArtifactS3Key,
                status,
                getCreatedAt()
        );
    }
}
