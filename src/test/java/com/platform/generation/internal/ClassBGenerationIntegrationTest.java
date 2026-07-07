package com.platform.generation.internal;

import com.platform.audit.api.AuditService;
import com.platform.evidence.api.ExtractedFactDto;
import com.platform.evidence.api.FactQueryService;
import com.platform.generation.api.DraftSectionDto;
import com.platform.generation.api.EvidenceMappingDto;
import com.platform.generation.api.GenerateSectionCommand;
import com.platform.generation.events.SectionGenerated;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.context.ApplicationEventPublisher;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class ClassBGenerationIntegrationTest {

    private SectionTemplateRepository templateRepository;
    private DraftSectionRepository draftSectionRepository;
    private SectionVersionRepository sectionVersionRepository;
    private ClassATemplateEngine templateEngine;
    private ClassBTableRenderer classBTableRenderer;
    private FactQueryService factQueryService;
    private AuditService auditService;
    private ApplicationEventPublisher eventPublisher;

    private GenerationServiceImpl generationService;

    private final UUID orgId = UUID.randomUUID();
    private final UUID filingId = UUID.randomUUID();
    private final UUID draftId = UUID.randomUUID();
    private final UUID versionId = UUID.randomUUID();
    private final UUID factId = UUID.randomUUID();

    @BeforeEach
    void setUp() {
        templateRepository = mock(SectionTemplateRepository.class);
        draftSectionRepository = mock(DraftSectionRepository.class);
        sectionVersionRepository = mock(SectionVersionRepository.class);
        templateEngine = mock(ClassATemplateEngine.class);
        classBTableRenderer = mock(ClassBTableRenderer.class);
        factQueryService = mock(FactQueryService.class);
        auditService = mock(AuditService.class);
        eventPublisher = mock(ApplicationEventPublisher.class);

        generationService = new GenerationServiceImpl(
                templateRepository,
                draftSectionRepository,
                sectionVersionRepository,
                templateEngine,
                classBTableRenderer,
                factQueryService,
                auditService,
                eventPublisher
        );
    }

    @Test
    void generatesClassBSectionAndPublishesEvent() {
        GenerateSectionCommand cmd = new GenerateSectionCommand(orgId, filingId, "CAPITAL_STRUCTURE", "user-123");

        ClassBTableRenderer.RenderedTableResult renderRes = new ClassBTableRenderer.RenderedTableResult(
                "| Issued Capital | ₹10,00,000 |",
                List.of(factId),
                "The capital structure is presented below."
        );
        when(classBTableRenderer.render(filingId, "CAPITAL_STRUCTURE")).thenReturn(renderRes);

        DraftSection draftSection = new DraftSection(orgId, filingId, "CAPITAL_STRUCTURE", "CLASS_B", "TABLE_AND_NARRATIVE");
        DraftSection mockDs = mockDraftSectionWithId(draftSection, draftId);

        when(draftSectionRepository.findByFilingIdAndSectionCodeAndDeletedAtIsNull(filingId, "CAPITAL_STRUCTURE"))
                .thenReturn(Optional.of(draftSection));
        when(draftSectionRepository.save(any(DraftSection.class))).thenReturn(mockDs);

        SectionVersion savedVersion = new SectionVersion(
                orgId, filingId, draftId, 1,
                renderRes.narrativeWrapper() + "\n\n" + renderRes.markdownTable(),
                "dummyhash", List.of(factId), null, "user-123"
        );
        SectionVersion mockVer = mockVersionWithId(savedVersion, versionId);

        when(sectionVersionRepository.findFirstByDraftSectionIdOrderByVersionNumberDesc(any()))
                .thenReturn(Optional.empty());
        when(sectionVersionRepository.save(any(SectionVersion.class))).thenReturn(mockVer);

        DraftSectionDto dto = generationService.generateClassB(cmd);

        assertThat(dto).isNotNull();
        assertThat(dto.sectionCode()).isEqualTo("CAPITAL_STRUCTURE");

        ArgumentCaptor<SectionGenerated> eventCaptor = ArgumentCaptor.forClass(SectionGenerated.class);
        verify(eventPublisher).publishEvent(eventCaptor.capture());
        SectionGenerated event = eventCaptor.getValue();
        assertThat(event.evidenceFactIds()).containsExactly(factId);
        assertThat(event.sectionVersionId()).isEqualTo(versionId);
    }

    @Test
    void resolvesEvidenceMappingBySectionVersion() {
        SectionVersion version = new SectionVersion(
                orgId, filingId, draftId, 1,
                "Content", "hash", List.of(factId), null, "SYSTEM"
        );
        SectionVersion mockVer = mockVersionWithId(version, versionId);
        when(sectionVersionRepository.findById(versionId)).thenReturn(Optional.of(mockVer));

        ExtractedFactDto fact = new ExtractedFactDto(
                factId, orgId, filingId, "ISSUER", null, "paid_up_capital",
                null, new BigDecimal("5000000.00"), null, null, "INR",
                UUID.randomUUID(), "UPLOAD", 12, "{\"x\":10,\"y\":20,\"w\":100,\"h\":15}",
                "GEMINI_PRO", BigDecimal.ONE, "VERIFIED", false, Instant.now()
        );
        when(factQueryService.findById(factId)).thenReturn(Optional.of(fact));

        List<EvidenceMappingDto> mappings = generationService.findEvidenceMappingByVersion(versionId);

        assertThat(mappings).hasSize(1);
        EvidenceMappingDto mapping = mappings.get(0);
        assertThat(mapping.factId()).isEqualTo(factId);
        assertThat(mapping.fieldName()).isEqualTo("paid_up_capital");
        assertThat(mapping.valueNumeric()).isEqualTo(new BigDecimal("5000000.00"));
        assertThat(mapping.pageNumber()).isEqualTo(12);
        assertThat(mapping.boundingBox()).isEqualTo("{\"x\":10,\"y\":20,\"w\":100,\"h\":15}");
        assertThat(mapping.verificationStatus()).isEqualTo("VERIFIED");
    }

    private DraftSection mockDraftSectionWithId(DraftSection ds, UUID id) {
        DraftSection mockDs = mock(DraftSection.class);
        when(mockDs.getId()).thenReturn(id);
        when(mockDs.getOrganizationId()).thenReturn(ds.getOrganizationId());
        when(mockDs.getFilingId()).thenReturn(ds.getFilingId());
        when(mockDs.getSectionCode()).thenReturn(ds.getSectionCode());
        when(mockDs.getSectionClass()).thenReturn("CLASS_B");
        when(mockDs.toDto()).thenReturn(new DraftSectionDto(
                id, ds.getOrganizationId(), ds.getFilingId(), ds.getSectionCode(),
                "CLASS_B", versionId, "DRAFT", "TABLE_AND_NARRATIVE", Instant.now(), Instant.now()
        ));
        return mockDs;
    }

    private SectionVersion mockVersionWithId(SectionVersion ver, UUID id) {
        SectionVersion mockVer = mock(SectionVersion.class);
        when(mockVer.getId()).thenReturn(id);
        when(mockVer.getOrganizationId()).thenReturn(ver.getOrganizationId());
        when(mockVer.getFilingId()).thenReturn(ver.getFilingId());
        when(mockVer.getDraftSectionId()).thenReturn(ver.getDraftSectionId());
        when(mockVer.getVersionNumber()).thenReturn(ver.getVersionNumber());
        when(mockVer.getContent()).thenReturn(ver.getContent());
        when(mockVer.getContentHash()).thenReturn(ver.getContentHash());
        when(mockVer.getEvidenceFactIdsJson()).thenReturn(ver.getEvidenceFactIdsJson());
        return mockVer;
    }
}
