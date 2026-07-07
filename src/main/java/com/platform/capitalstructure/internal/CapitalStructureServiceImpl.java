package com.platform.capitalstructure.internal;

import com.platform.audit.api.AuditEntry;
import com.platform.audit.api.AuditService;
import com.platform.capitalstructure.api.CapTableSnapshotDto;
import com.platform.capitalstructure.api.CapitalStructureEventDto;
import com.platform.capitalstructure.api.CapitalStructureService;
import com.platform.capitalstructure.api.RecordEventCommand;
import com.platform.capitalstructure.api.ShareholderDto;
import com.platform.capitalstructure.events.CapTableGapDetected;
import com.platform.capitalstructure.events.CapTableRecomputed;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
class CapitalStructureServiceImpl implements CapitalStructureService {

    private static final String ENTITY_EVENT = "capital_structure_event";
    private static final String ENTITY_SHAREHOLDER = "shareholder";
    private static final String ENTITY_SNAPSHOT = "cap_table_snapshot";

    private final CapitalStructureEventRepository eventRepository;
    private final ShareholderRepository shareholderRepository;
    private final CapTableSnapshotRepository snapshotRepository;
    private final CapTableRollForwardEngine engine;
    private final AuditService auditService;
    private final ApplicationEventPublisher events;

    CapitalStructureServiceImpl(
            CapitalStructureEventRepository eventRepository,
            ShareholderRepository shareholderRepository,
            CapTableSnapshotRepository snapshotRepository,
            CapTableRollForwardEngine engine,
            AuditService auditService,
            ApplicationEventPublisher events) {
        this.eventRepository = eventRepository;
        this.shareholderRepository = shareholderRepository;
        this.snapshotRepository = snapshotRepository;
        this.engine = engine;
        this.auditService = auditService;
        this.events = events;
    }

    @Override
    @Transactional
    public CapitalStructureEventDto recordEvent(RecordEventCommand cmd) {
        if (cmd.quantity() <= 0) {
            throw new IllegalArgumentException("Capital structure event quantity must be > 0");
        }

        CapitalStructureEvent event = new CapitalStructureEvent(
                cmd.organizationId(),
                cmd.filingId(),
                cmd.eventDate(),
                cmd.eventType(),
                cmd.instrument(),
                cmd.quantity(),
                cmd.faceValue(),
                cmd.issuePrice(),
                cmd.considerationType(),
                cmd.allotteePartyId(),
                cmd.allotteeName(),
                cmd.sourceFactIds()
        );

        event = eventRepository.save(event);
        auditService.record(AuditEntry.created(ENTITY_EVENT, event.getId(),
                cmd.eventType() + " of " + cmd.quantity() + " shares to " + cmd.allotteeName()));

        recomputeCapTable(cmd.filingId(), cmd.eventDate());
        verifyAllotmentContinuity(cmd.filingId());

        return event.toDto();
    }

    @Override
    @Transactional
    public ShareholderDto registerShareholder(UUID organizationId, UUID filingId, String name, String pan, String partyType, UUID directorId) {
        Shareholder shareholder = new Shareholder(organizationId, filingId, name, pan, partyType, directorId);
        shareholder = shareholderRepository.save(shareholder);
        auditService.record(AuditEntry.created(ENTITY_SHAREHOLDER, shareholder.getId(), "Name: " + name));
        return shareholder.toDto();
    }

    @Override
    @Transactional(readOnly = true)
    public List<CapitalStructureEventDto> findEventsByFiling(UUID filingId) {
        return eventRepository.findByFilingIdAndDeletedAtIsNullOrderByEventDateAsc(filingId).stream()
                .map(CapitalStructureEvent::toDto)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<ShareholderDto> findShareholdersByFiling(UUID filingId) {
        return shareholderRepository.findByFilingIdAndDeletedAtIsNullOrderByNameAsc(filingId).stream()
                .map(Shareholder::toDto)
                .toList();
    }

    @Override
    @Transactional
    public CapTableSnapshotDto recomputeCapTable(UUID filingId, LocalDate asOfDate) {
        List<CapitalStructureEvent> evs = eventRepository.findByFilingIdAndEventDateLessThanEqualAndDeletedAtIsNullOrderByEventDateAsc(filingId, asOfDate);
        List<Shareholder> shareholders = shareholderRepository.findByFilingIdAndDeletedAtIsNullOrderByNameAsc(filingId);
        if (evs.isEmpty()) {
            return null;
        }

        UUID orgId = evs.get(0).getOrganizationId();
        CapTableRollForwardEngine.RollForwardResult res = engine.calculate(evs, shareholders, asOfDate);

        CapTableSnapshot snapshot = new CapTableSnapshot(
                orgId,
                filingId,
                asOfDate,
                res.totalShares(),
                res.paidUpCapital(),
                res.holdingsJson(),
                res.promoterPercentage()
        );

        snapshot = snapshotRepository.save(snapshot);
        auditService.record(AuditEntry.created(ENTITY_SNAPSHOT, snapshot.getId(), "Total shares: " + res.totalShares()));

        events.publishEvent(new CapTableRecomputed(
                snapshot.getId(),
                snapshot.getOrganizationId(),
                snapshot.getFilingId(),
                snapshot.getSnapshotDate(),
                snapshot.getTotalShares(),
                snapshot.getPaidUpCapital(),
                snapshot.getPromoterHoldingPercentage()));

        return snapshot.toDto();
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<CapTableSnapshotDto> findLatestSnapshot(UUID filingId) {
        return snapshotRepository.findFirstByFilingIdOrderBySnapshotDateDesc(filingId)
                .map(CapTableSnapshot::toDto);
    }

    @Override
    @Transactional
    public void verifyAllotmentContinuity(UUID filingId) {
        List<CapitalStructureEvent> evs = eventRepository.findByFilingIdAndDeletedAtIsNullOrderByEventDateAsc(filingId);
        if (evs.size() < 2) {
            return;
        }

        // Detect gaps: e.g. if two allotment events have unexplained date gaps > 5 years or share count discontinuity
        for (int i = 0; i < evs.size() - 1; i++) {
            CapitalStructureEvent curr = evs.get(i);
            CapitalStructureEvent next = evs.get(i + 1);
            if (curr.getEventDate().plusYears(10).isBefore(next.getEventDate())) {
                events.publishEvent(new CapTableGapDetected(
                        curr.getOrganizationId(),
                        filingId,
                        curr.getEventDate(),
                        next.getEventDate(),
                        "Allotment history discontinuity detected between " + curr.getEventDate() + " and " + next.getEventDate()));
            }
        }
    }
}
