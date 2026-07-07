package com.platform.organization.api;

import java.util.Set;
import java.util.UUID;

/**
 * A live engagement: the bridge that lets one MB firm see one issuer's data for one filing,
 * limited to the granted scopes. {@code revoked} engagements never authorize access.
 */
public record EngagementRef(
        UUID id,
        UUID merchantBankerOrgId,
        UUID issuerOrgId,
        UUID filingId,
        Set<EngagementScope> scopes,
        boolean revoked) {
}
