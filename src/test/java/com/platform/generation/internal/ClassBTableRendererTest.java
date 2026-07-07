package com.platform.generation.internal;

import com.platform.capitalstructure.api.CapTableSnapshotDto;
import com.platform.capitalstructure.api.CapitalStructureService;
import com.platform.capitalstructure.api.ShareholderDto;
import com.platform.evidence.api.ExtractedFactDto;
import com.platform.evidence.api.FactQueryService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class ClassBTableRendererTest {

    private FactQueryService factQueryService;
    private CapitalStructureService capitalStructureService;
    private ClassBTableRenderer renderer;

    private final UUID filingId = UUID.randomUUID();
    private final UUID orgId = UUID.randomUUID();

    @BeforeEach
    void setUp() {
        factQueryService = mock(FactQueryService.class);
        capitalStructureService = mock(CapitalStructureService.class);
        renderer = new ClassBTableRenderer(factQueryService, capitalStructureService);
    }

    @Test
    void rendersCapitalStructureWithSnapshotAndFacts() {
        UUID factId = UUID.randomUUID();
        ExtractedFactDto fact = new ExtractedFactDto(
                factId, orgId, filingId, "ISSUER", null, "share_capital",
                null, new BigDecimal("1000000.00"), null, null, "INR",
                UUID.randomUUID(), "UPLOAD", 1, null, "OCR", BigDecimal.ONE, "VERIFIED", false, Instant.now()
        );

        CapTableSnapshotDto snapshot = new CapTableSnapshotDto(
                UUID.randomUUID(), orgId, filingId, LocalDate.now(),
                100000L, new BigDecimal("1000000.00"), "[]", new BigDecimal("75.50"), Instant.now()
        );

        ShareholderDto sh = new ShareholderDto(
                UUID.randomUUID(), orgId, filingId, "Promoter One", "ABCDE1234F", "PROMOTER", null, Instant.now()
        );

        when(capitalStructureService.findLatestSnapshot(filingId)).thenReturn(Optional.of(snapshot));
        when(capitalStructureService.findShareholdersByFiling(filingId)).thenReturn(List.of(sh));
        when(factQueryService.findByFilingAndEntityType(filingId, "ISSUER")).thenReturn(List.of(fact));

        ClassBTableRenderer.RenderedTableResult res = renderer.render(filingId, "CAPITAL_STRUCTURE");

        assertThat(res.boundFactIds()).containsExactly(factId);
        assertThat(res.markdownTable()).contains("1000000.00", "75.50%", "Promoter One", "ABCDE1234F");
        assertThat(res.narrativeWrapper()).contains("capital structure of the Company");
    }

    @Test
    void rendersDirectorParticulars() {
        UUID fact1 = UUID.randomUUID();
        UUID fact2 = UUID.randomUUID();

        ExtractedFactDto dir1 = new ExtractedFactDto(
                fact1, orgId, filingId, "DIRECTOR", "00112233", "name",
                null, null, null, "Rajesh Kumar", null,
                UUID.randomUUID(), "UPLOAD", 2, null, "OCR", BigDecimal.ONE, "VERIFIED", false, Instant.now()
        );

        ExtractedFactDto dir2 = new ExtractedFactDto(
                fact2, orgId, filingId, "DIRECTOR", "00445566", "name",
                null, null, null, "Sunita Sharma", null,
                UUID.randomUUID(), "UPLOAD", 3, null, "OCR", BigDecimal.ONE, "VERIFIED", false, Instant.now()
        );

        when(factQueryService.findByFilingAndEntityType(filingId, "DIRECTOR")).thenReturn(List.of(dir1, dir2));

        ClassBTableRenderer.RenderedTableResult res = renderer.render(filingId, "DIRECTOR_PARTICULARS");

        assertThat(res.boundFactIds()).containsExactlyInAnyOrder(fact1, fact2);
        assertThat(res.markdownTable()).contains("Rajesh Kumar", "00112233", "Sunita Sharma", "00445566");
    }

    @Test
    void rendersUnverifiedMarkerWhenNoFactsAvailable() {
        when(factQueryService.findByFilingAndEntityType(filingId, "LITIGATION")).thenReturn(List.of());

        ClassBTableRenderer.RenderedTableResult res = renderer.render(filingId, "LITIGATION_TABLES");

        assertThat(res.boundFactIds()).isEmpty();
        assertThat(res.markdownTable()).contains(ClassBTableRenderer.UNVERIFIED_MARKER);
    }
}
