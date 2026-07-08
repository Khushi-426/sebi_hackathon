package com.platform.filing.api;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * The filing aggregate root's public surface (§3.6). Other modules learn a filing's exchange, status,
 * and pinned rule-set only through here — never by reaching into filing tables.
 */
public interface FilingService {

    /**
     * Open a filing. Pins the rule-set version effective on {@code startDate} for the exchange (G3);
     * if none is published yet the pin is left null and must be set before rule evaluation.
     */
    FilingDto create(CreateFilingCommand command);

    Optional<FilingDto> find(UUID filingId);

    /** @throws IllegalArgumentException if the filing does not exist */
    FilingDto require(UUID filingId);

    List<FilingDto> findByMerchantBankerFirm(UUID merchantBankerFirmId, FilingStatus status);

    /**
     * Move a filing to {@code target}. Rejects transitions the state machine disallows.
     *
     * @throws IllegalStateException if the transition is not permitted from the current status
     */
    FilingDto transition(UUID filingId, FilingStatus target, UUID actorId, String reason);

    /** The rule-set version this filing is pinned to, if any. */
    Optional<UUID> getPinnedRuleSet(UUID filingId);

    /** Explicit, audited re-pin (§3.6) — an MB decision, never silent. */
    FilingDto repinRuleSet(UUID filingId, UUID ruleSetVersionId, UUID actorId, String reason);

    List<FilingStatusHistoryDto> statusHistory(UUID filingId);
}
