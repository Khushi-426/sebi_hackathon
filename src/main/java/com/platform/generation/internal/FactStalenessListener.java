package com.platform.generation.internal;

import com.platform.evidence.events.FactInvalidated;
import com.platform.evidence.events.FactUpdated;
import com.platform.generation.events.SectionStale;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Component
class FactStalenessListener {

    private final DraftSectionRepository draftSectionRepository;
    private final SectionVersionRepository sectionVersionRepository;
    private final ApplicationEventPublisher eventPublisher;

    FactStalenessListener(DraftSectionRepository draftSectionRepository,
                          SectionVersionRepository sectionVersionRepository,
                          ApplicationEventPublisher eventPublisher) {
        this.draftSectionRepository = draftSectionRepository;
        this.sectionVersionRepository = sectionVersionRepository;
        this.eventPublisher = eventPublisher;
    }

    @EventListener
    @Transactional
    public void onFactUpdated(FactUpdated event) {
        checkAndMarkStale(event.filingId(), event.organizationId(), event.factId(), "Fact updated: " + event.cause());
    }

    @EventListener
    @Transactional
    public void onFactInvalidated(FactInvalidated event) {
        checkAndMarkStale(event.filingId(), event.organizationId(), event.factId(), "Fact invalidated: " + event.cause());
    }

    private void checkAndMarkStale(UUID filingId, UUID organizationId, UUID factId, String reason) {
        if (filingId == null || factId == null) {
            return;
        }

        List<DraftSection> sections = draftSectionRepository.findByFilingIdAndDeletedAtIsNull(filingId);
        String factIdStr = factId.toString();

        for (DraftSection section : sections) {
            if ("FINALIZED".equals(section.getReviewStatus()) || "STALE".equals(section.getReviewStatus())) {
                continue;
            }
            if (section.getCurrentSectionVersionId() != null) {
                Optional<SectionVersion> versionOpt = sectionVersionRepository.findById(section.getCurrentSectionVersionId());
                if (versionOpt.isPresent() && versionOpt.get().getEvidenceFactIdsJson().contains(factIdStr)) {
                    section.markStale();
                    draftSectionRepository.save(section);
                    eventPublisher.publishEvent(new SectionStale(
                            section.getId(),
                            organizationId,
                            filingId,
                            section.getSectionCode(),
                            section.getCurrentSectionVersionId(),
                            factId,
                            reason
                    ));
                }
            }
        }
    }
}
