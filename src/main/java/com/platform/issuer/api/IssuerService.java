package com.platform.issuer.api;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface IssuerService {

    /**
     * Register an issuer. CIN is format-validated first (§3.4) — a malformed CIN is rejected before
     * any dependent registry pull can be scheduled.
     *
     * @throws IllegalArgumentException if the CIN fails validation
     */
    IssuerDto create(CreateIssuerCommand command);

    Optional<IssuerDto> find(UUID issuerId);

    /** @throws IllegalArgumentException if the issuer does not exist */
    IssuerDto require(UUID issuerId);

    Optional<IssuerRef> findRef(UUID issuerId);

    PartyDto addParty(UUID issuerId, PartyType partyType, String name, String identifier, String role);

    List<PartyDto> parties(UUID issuerId, PartyType partyType);
}
