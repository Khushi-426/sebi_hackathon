package com.platform.filing.internal;

import com.platform.ruleengine.events.RuleSetPublished;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * Impact analysis on rule-set publication (§3.6, §7.4). Surfaces in-progress filings whose pinned
 * set differs from the newly published one — it never silently re-pins; re-pinning stays an explicit,
 * audited MB decision.
 */
@Component
class RuleSetPublishedListener {

    private static final Logger log = LoggerFactory.getLogger(RuleSetPublishedListener.class);

    private final FilingRepository filingRepository;

    RuleSetPublishedListener(FilingRepository filingRepository) {
        this.filingRepository = filingRepository;
    }

    @EventListener
    void on(RuleSetPublished event) {
        List<Filing> pinned = filingRepository.findByRuleSetVersionIdIsNotNull();
        long affected = pinned.stream()
                .filter(f -> f.getExchange().name().equals(event.exchangeScope()))
                .filter(f -> !f.getStatus().isTerminal())
                .filter(f -> !event.ruleSetVersionId().equals(f.getRuleSetVersionId()))
                .count();
        if (affected > 0) {
            log.info("Rule set {} ({}) published: {} in-progress filing(s) pinned to an older set — "
                    + "surfacing for merchant-banker re-pin decision", event.name(), event.exchangeScope(), affected);
        }
    }
}
