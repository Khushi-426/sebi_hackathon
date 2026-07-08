package com.platform.issuer.internal;

import com.platform.issuer.api.PartyType;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

interface IssuerPartyRepository extends JpaRepository<IssuerParty, UUID> {

    List<IssuerParty> findByIssuerId(UUID issuerId);

    List<IssuerParty> findByIssuerIdAndPartyType(UUID issuerId, PartyType partyType);
}
