package com.platform.generation.internal;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.platform.audit.api.AuditEntry;
import com.platform.audit.api.AuditService;
import com.platform.evidence.api.ExtractedFactDto;
import com.platform.evidence.api.FactQueryService;
import com.platform.generation.api.DraftSectionDto;
import com.platform.generation.api.EvidenceMappingDto;
import com.platform.generation.api.GenerateSectionCommand;
import com.platform.generation.api.GenerationService;
import com.platform.generation.api.SectionTemplateDto;
import com.platform.generation.api.SectionVersionDto;
import com.platform.generation.events.SectionGenerated;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
class GenerationServiceImpl implements GenerationService {

    private static final String ENTITY_SECTION_VERSION = "section_version";
    private static final ObjectMapper MAPPER = new ObjectMapper();

    private final SectionTemplateRepository templateRepository;
    private final DraftSectionRepository draftSectionRepository;
    private final SectionVersionRepository sectionVersionRepository;
    private final ClassATemplateEngine templateEngine;
    private final ClassBTableRenderer classBTableRenderer;
    private final FactQueryService factQueryService;
    private final AuditService auditService;
    private final ApplicationEventPublisher eventPublisher;

    GenerationServiceImpl(SectionTemplateRepository templateRepository,
                          DraftSectionRepository draftSectionRepository,
                          SectionVersionRepository sectionVersionRepository,
                          ClassATemplateEngine templateEngine,
                          ClassBTableRenderer classBTableRenderer,
                          FactQueryService factQueryService,
                          AuditService auditService,
                          ApplicationEventPublisher eventPublisher) {
        this.templateRepository = templateRepository;
        this.draftSectionRepository = draftSectionRepository;
        this.sectionVersionRepository = sectionVersionRepository;
        this.templateEngine = templateEngine;
        this.classBTableRenderer = classBTableRenderer;
        this.factQueryService = factQueryService;
        this.auditService = auditService;
        this.eventPublisher = eventPublisher;
    }

    @Override
    @Transactional
    public DraftSectionDto generateClassA(GenerateSectionCommand cmd) {
        SectionTemplate template = templateRepository.findBySectionCodeAndActiveTrue(cmd.sectionCode())
                .orElseThrow(() -> new IllegalArgumentException("Active section template not found for code: " + cmd.sectionCode()));

        if (!"CLASS_A".equals(template.getSectionClass())) {
            throw new IllegalArgumentException("Only CLASS_A sections can be generated via pure template substitution. Code: " + cmd.sectionCode());
        }

        List<ExtractedFactDto> availableFacts = factQueryService.findByFiling(cmd.filingId());
        ClassATemplateEngine.SubstitutionResult subResult = templateEngine.substitute(template.getTemplateContent(), availableFacts);

        String contentHash = computeSha256(subResult.generatedContent());

        DraftSection draftSection = draftSectionRepository.findByFilingIdAndSectionCodeAndDeletedAtIsNull(cmd.filingId(), cmd.sectionCode())
                .orElseGet(() -> new DraftSection(cmd.organizationId(), cmd.filingId(), cmd.sectionCode(), "CLASS_A", "TEMPLATE_SUBSTITUTION"));
        if (draftSection.getId() == null) {
            draftSection = draftSectionRepository.save(draftSection);
        }

        int versionNumber = sectionVersionRepository.findFirstByDraftSectionIdOrderByVersionNumberDesc(draftSection.getId())
                .map(v -> v.getVersionNumber() + 1)
                .orElse(1);

        SectionVersion version = new SectionVersion(
                cmd.organizationId(),
                cmd.filingId(),
                draftSection.getId(),
                versionNumber,
                subResult.generatedContent(),
                contentHash,
                subResult.boundFactIds(),
                null,
                cmd.actorId() != null ? cmd.actorId() : "SYSTEM"
        );
        version = sectionVersionRepository.save(version);

        draftSection.markGenerated(version.getId(), subResult.hasUnverifiedPlaceholders());
        draftSection = draftSectionRepository.save(draftSection);

        auditService.record(AuditEntry.created(ENTITY_SECTION_VERSION, version.getId(), "Section: " + cmd.sectionCode() + ", v" + versionNumber + ", hash: " + contentHash));

        eventPublisher.publishEvent(new SectionGenerated(
                draftSection.getId(),
                cmd.organizationId(),
                cmd.filingId(),
                cmd.sectionCode(),
                version.getId(),
                subResult.boundFactIds(),
                subResult.hasUnverifiedPlaceholders()
        ));

        return draftSection.toDto();
    }

    @Override
    @Transactional
    public SectionTemplateDto registerTemplate(String sectionCode, String sectionClass, String name, String content) {
        SectionTemplate template = templateRepository.findBySectionCode(sectionCode)
                .orElseGet(() -> new SectionTemplate(sectionCode, sectionClass, name, content));
        template.updateContent(name, content, true);
        template = templateRepository.save(template);
        return template.toDto();
    }

    @Override
    @Transactional(readOnly = true)
    public List<DraftSectionDto> findSectionsByFiling(UUID filingId) {
        return draftSectionRepository.findByFilingIdAndDeletedAtIsNull(filingId).stream()
                .map(DraftSection::toDto)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<DraftSectionDto> findSectionByFilingAndCode(UUID filingId, String sectionCode) {
        return draftSectionRepository.findByFilingIdAndSectionCodeAndDeletedAtIsNull(filingId, sectionCode)
                .map(DraftSection::toDto);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<SectionVersionDto> findVersionById(UUID versionId) {
        return sectionVersionRepository.findById(versionId).map(SectionVersion::toDto);
    }

    @Override
    @Transactional(readOnly = true)
    public List<SectionVersionDto> findVersionHistory(UUID draftSectionId) {
        return sectionVersionRepository.findByDraftSectionIdOrderByVersionNumberDesc(draftSectionId).stream()
                .map(SectionVersion::toDto)
                .toList();
    }

    @Override
    @Transactional
    public DraftSectionDto generateClassB(GenerateSectionCommand cmd) {
        ClassBTableRenderer.RenderedTableResult res = classBTableRenderer.render(cmd.filingId(), cmd.sectionCode());
        String fullContent = res.narrativeWrapper() + "\n\n" + res.markdownTable();
        boolean hasUnverified = fullContent.contains(ClassBTableRenderer.UNVERIFIED_MARKER)
                || fullContent.contains(ClassATemplateEngine.UNVERIFIED_MARKER);

        String contentHash = computeSha256(fullContent);

        DraftSection draftSection = draftSectionRepository.findByFilingIdAndSectionCodeAndDeletedAtIsNull(cmd.filingId(), cmd.sectionCode())
                .orElseGet(() -> new DraftSection(cmd.organizationId(), cmd.filingId(), cmd.sectionCode(), "CLASS_B", "TABLE_AND_NARRATIVE"));
        if (draftSection.getId() == null) {
            draftSection = draftSectionRepository.save(draftSection);
        }

        int versionNumber = sectionVersionRepository.findFirstByDraftSectionIdOrderByVersionNumberDesc(draftSection.getId())
                .map(v -> v.getVersionNumber() + 1)
                .orElse(1);

        SectionVersion version = new SectionVersion(
                cmd.organizationId(),
                cmd.filingId(),
                draftSection.getId(),
                versionNumber,
                fullContent,
                contentHash,
                res.boundFactIds(),
                null,
                cmd.actorId() != null ? cmd.actorId() : "SYSTEM"
        );
        version = sectionVersionRepository.save(version);

        draftSection.markGenerated(version.getId(), hasUnverified);
        draftSection = draftSectionRepository.save(draftSection);

        auditService.record(AuditEntry.created(ENTITY_SECTION_VERSION, version.getId(),
                "Class B Section: " + cmd.sectionCode() + ", v" + versionNumber + ", hash: " + contentHash));

        eventPublisher.publishEvent(new SectionGenerated(
                draftSection.getId(),
                cmd.organizationId(),
                cmd.filingId(),
                cmd.sectionCode(),
                version.getId(),
                res.boundFactIds(),
                hasUnverified
        ));

        return draftSection.toDto();
    }

    @Override
    @Transactional(readOnly = true)
    public List<EvidenceMappingDto> findEvidenceMappingByVersion(UUID sectionVersionId) {
        SectionVersion version = sectionVersionRepository.findById(sectionVersionId)
                .orElseThrow(() -> new IllegalArgumentException("Section version not found: " + sectionVersionId));
        String json = version.getEvidenceFactIdsJson();
        if (json == null || json.isEmpty() || "[]".equals(json)) {
            return List.of();
        }
        try {
            List<String> idStrs = MAPPER.readValue(json, new TypeReference<List<String>>() {});
            List<EvidenceMappingDto> mappings = new ArrayList<>();
            for (String idStr : idStrs) {
                try {
                    UUID factId = UUID.fromString(idStr);
                    Optional<ExtractedFactDto> factOpt = factQueryService.findById(factId);
                    if (factOpt.isPresent()) {
                        ExtractedFactDto f = factOpt.get();
                        mappings.add(new EvidenceMappingDto(
                                f.id(),
                                f.entityType(),
                                f.entityRef(),
                                f.fieldName(),
                                f.valueText() != null ? f.valueText() : f.valueJson(),
                                f.valueNumeric(),
                                f.unit(),
                                f.sourceDocumentId(),
                                f.pageNumber(),
                                f.boundingBox(),
                                f.sourceChannel(),
                                f.verificationStatus()
                        ));
                    }
                } catch (Exception e) {
                    // skip invalid UUID or fact
                }
            }
            return mappings;
        } catch (Exception e) {
            return List.of();
        }
    }

    @Override
    @Transactional
    public void updateSectionReviewStatus(UUID draftSectionId, String reviewStatus) {
        DraftSection section = draftSectionRepository.findById(draftSectionId)
                .orElseThrow(() -> new IllegalArgumentException("Draft section not found: " + draftSectionId));
        section.setReviewStatus(reviewStatus);
        draftSectionRepository.save(section);
        auditService.record(com.platform.audit.api.AuditEntry.transition("DRAFT_SECTION", draftSectionId, "Updated status to " + reviewStatus));
    }

    private String computeSha256(String input) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            byte[] hash = md.digest(input.getBytes(StandardCharsets.UTF_8));
            StringBuilder hexString = new StringBuilder(2 * hash.length);
            for (byte b : hash) {
                String hex = Integer.toHexString(0xff & b);
                if (hex.length() == 1) {
                    hexString.append('0');
                }
                hexString.append(hex);
            }
            return hexString.toString();
        } catch (Exception e) {
            throw new RuntimeException("Failed to compute SHA-256", e);
        }
    }
}

