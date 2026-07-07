package com.platform.capitalstructure.internal;

import com.platform.capitalstructure.api.ShareholderDto;
import com.platform.shared.domain.TenantScopedEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "shareholder")
class Shareholder extends TenantScopedEntity {

    @Column(name = "filing_id", nullable = false)
    private UUID filingId;

    @Column(name = "name", nullable = false, length = 256)
    private String name;

    @Column(name = "pan", length = 10)
    private String pan;

    @Column(name = "party_type", nullable = false, length = 32)
    private String partyType;

    @Column(name = "director_id")
    private UUID directorId;

    @Column(name = "deleted_at")
    private Instant deletedAt;

    protected Shareholder() {
        // JPA
    }

    Shareholder(UUID organizationId, UUID filingId, String name, String pan, String partyType, UUID directorId) {
        setOrganizationId(organizationId);
        this.filingId = filingId;
        this.name = name;
        this.pan = pan;
        this.partyType = partyType;
        this.directorId = directorId;
    }

    UUID getFilingId() {
        return filingId;
    }

    String getName() {
        return name;
    }

    String getPan() {
        return pan;
    }

    String getPartyType() {
        return partyType;
    }

    UUID getDirectorId() {
        return directorId;
    }

    Instant getDeletedAt() {
        return deletedAt;
    }

    void setDeletedAt(Instant deletedAt) {
        this.deletedAt = deletedAt;
    }

    ShareholderDto toDto() {
        return new ShareholderDto(
                getId(),
                getOrganizationId(),
                filingId,
                name,
                pan,
                partyType,
                directorId,
                getCreatedAt()
        );
    }
}
