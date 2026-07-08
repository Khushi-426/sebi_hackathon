package com.platform.filing.api;

import java.time.LocalDate;
import java.util.UUID;

/**
 * Request to open a new filing. {@code startDate} is the effective date used to pin the rule set
 * (G3) — usually the mandate/kickoff date.
 */
public record CreateFilingCommand(
        UUID organizationId,
        UUID issuerId,
        UUID merchantBankerFirmId,
        Exchange exchange,
        String projectName,
        LocalDate startDate) {
}
