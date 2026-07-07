package com.platform.organization.api;

import java.util.Optional;
import java.util.Set;
import java.util.UUID;

/**
 * The gatekeeper of cross-tenant access. Every place that would join issuer data to an MB firm
 * first asks {@link #activeEngagement} — there is no other authorized path.
 */
public interface EngagementService {

    /**
     * Grant an MB firm scoped access to an issuer's filing.
     *
     * @throws IllegalArgumentException if the org types are wrong (mb must be MB_FIRM, issuer must
     *                                  be ISSUER_COMPANY) or an active engagement already exists
     */
    EngagementRef grant(UUID merchantBankerOrgId, UUID issuerOrgId, UUID filingId, Set<EngagementScope> scopes);

    /** Revoke an engagement. Idempotent: revoking an already-revoked engagement is a no-op. */
    void revoke(UUID engagementId);

    /** The active (non-revoked) engagement for this MB↔issuer↔filing triple, if any. */
    Optional<EngagementRef> activeEngagement(UUID merchantBankerOrgId, UUID issuerOrgId, UUID filingId);

    /** True iff an active engagement grants {@code scope} for this triple. */
    boolean hasScope(UUID merchantBankerOrgId, UUID issuerOrgId, UUID filingId, EngagementScope scope);
}
