package com.platform.issuer.api;

import java.util.UUID;

/**
 * A party in one of the issuer's registries. {@code identifier} holds the DIN for directors, PAN for
 * promoters, or CIN for group companies — the key registry snapshots and litigation screening use.
 */
public record PartyDto(
        UUID id,
        UUID issuerId,
        PartyType partyType,
        String name,
        String identifier,
        String role) {
}
