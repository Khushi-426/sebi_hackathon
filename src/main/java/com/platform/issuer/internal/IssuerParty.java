package com.platform.issuer.internal;

import com.platform.issuer.api.PartyDto;
import com.platform.issuer.api.PartyType;
import com.platform.shared.domain.BaseEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Table;

import java.util.UUID;

/**
 * A single row in one of the issuer's three party registries (promoter, director, group company).
 * {@code identifier} carries the DIN / PAN / CIN that registry snapshots and litigation screening
 * key off (§3.4).
 */
@Entity
@Table(name = "issuer_party")
public class IssuerParty extends BaseEntity {

    @Column(name = "issuer_id", nullable = false)
    private UUID issuerId;

    @Enumerated(EnumType.STRING)
    @Column(name = "party_type", nullable = false, length = 32)
    private PartyType partyType;

    @Column(name = "name", nullable = false, length = 256)
    private String name;

    @Column(name = "identifier", length = 32)
    private String identifier;

    @Column(name = "role", length = 128)
    private String role;

    protected IssuerParty() {}

    public IssuerParty(UUID issuerId, PartyType partyType, String name, String identifier, String role) {
        this.issuerId = issuerId;
        this.partyType = partyType;
        this.name = name;
        this.identifier = identifier;
        this.role = role;
    }

    public PartyDto toDto() {
        return new PartyDto(getId(), issuerId, partyType, name, identifier, role);
    }

    public UUID getIssuerId() { return issuerId; }
    public PartyType getPartyType() { return partyType; }
}
