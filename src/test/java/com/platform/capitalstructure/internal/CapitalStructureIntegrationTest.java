package com.platform.capitalstructure.internal;

import com.platform.audit.api.AuditService;
import com.platform.capitalstructure.api.RecordEventCommand;
import com.platform.capitalstructure.events.CapTableGapDetected;
import com.platform.capitalstructure.events.CapTableRecomputed;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.context.ApplicationEventPublisher;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class CapitalStructureIntegrationTest {

    private CapitalStructureServiceImpl service;
    private CapitalStructureEventRepository eventRepository;
    private ShareholderRepository shareholderRepository;
    private CapTableSnapshotRepository snapshotRepository;
    private CapTableRollForwardEngine engine;
    private AuditService auditService;
    private ApplicationEventPublisher events;

    @BeforeEach
    void setUp() {
        eventRepository = mock(CapitalStructureEventRepository.class);
        shareholderRepository = mock(ShareholderRepository.class);
        snapshotRepository = mock(CapTableSnapshotRepository.class);
        engine = new CapTableRollForwardEngine();
        auditService = mock(AuditService.class);
        events = mock(ApplicationEventPublisher.class);

        service = new CapitalStructureServiceImpl(
                eventRepository,
                shareholderRepository,
                snapshotRepository,
                engine,
                auditService,
                events
        );
    }

    @Test
    void recordEvent_TriggersRecomputationAndGapDetection() {
        UUID orgId = UUID.randomUUID();
        UUID filingId = UUID.randomUUID();

        CapitalStructureEvent event1 = new CapitalStructureEvent(orgId, filingId, LocalDate.of(2010, 1, 1), "ALLOTMENT", "EQUITY", 1000, BigDecimal.TEN, BigDecimal.TEN, "CASH", null, "Founder", null);
        CapitalStructureEvent event2 = new CapitalStructureEvent(orgId, filingId, LocalDate.of(2025, 1, 1), "ALLOTMENT", "EQUITY", 500, BigDecimal.TEN, BigDecimal.TEN, "CASH", null, "Investor", null);

        when(eventRepository.save(any())).thenAnswer(inv -> {
            CapitalStructureEvent e = inv.getArgument(0);
            try {
                var field = CapitalStructureEvent.class.getSuperclass().getDeclaredField("id");
                field.setAccessible(true);
                field.set(e, UUID.randomUUID());
            } catch (Exception ex) {}
            return e;
        });
        
        when(snapshotRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

        when(eventRepository.findByFilingIdAndEventDateLessThanEqualAndDeletedAtIsNullOrderByEventDateAsc(eq(filingId), any()))
                .thenReturn(List.of(event1, event2));
        
        when(eventRepository.findByFilingIdAndDeletedAtIsNullOrderByEventDateAsc(filingId))
                .thenReturn(List.of(event1, event2));

        RecordEventCommand cmd = new RecordEventCommand(orgId, filingId, LocalDate.of(2025, 1, 1), "ALLOTMENT", "EQUITY", 500, BigDecimal.TEN, BigDecimal.TEN, "CASH", null, "Investor", null);

        service.recordEvent(cmd);

        verify(auditService, times(2)).record(any());
        
        ArgumentCaptor<CapTableRecomputed> recomputeCaptor = ArgumentCaptor.forClass(CapTableRecomputed.class);
        ArgumentCaptor<CapTableGapDetected> gapCaptor = ArgumentCaptor.forClass(CapTableGapDetected.class);

        verify(events).publishEvent(recomputeCaptor.capture());
        verify(events).publishEvent(gapCaptor.capture());

        CapTableRecomputed recomputedEvent = recomputeCaptor.getValue();
        assertThat(recomputedEvent.totalShares()).isEqualTo(1500);

        CapTableGapDetected gapEvent = gapCaptor.getValue();
        assertThat(gapEvent.errorMessage()).contains("Allotment history discontinuity detected");
    }
}
