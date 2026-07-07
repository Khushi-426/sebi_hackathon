package com.platform.verification.internal;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.platform.evidence.api.ExtractedFactDto;
import com.platform.evidence.api.FactQueryService;
import com.platform.generation.api.GenerationService;
import com.platform.generation.api.SectionVersionDto;
import com.platform.audit.api.AuditEntry;
import com.platform.audit.api.AuditService;
import com.platform.verification.api.ClaimCheckDto;
import com.platform.verification.api.VerificationRunDto;
import com.platform.verification.api.VerificationService;
import com.platform.verification.events.VerificationFailed;
import com.platform.verification.events.VerificationPassed;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
@Transactional
class VerificationServiceImpl implements VerificationService {

    private static final Logger log = LoggerFactory.getLogger(VerificationServiceImpl.class);
    private static final String ENTITY_VERIFICATION_RUN = "verification_run";
    private static final ObjectMapper MAPPER = new ObjectMapper();

    private final VerificationRunRepository runRepository;
    private final ClaimCheckRepository claimRepository;
    private final G4VerificationEngine engine;
    private final GenerationService generationService;
    private final FactQueryService factQueryService;
    private final AuditService auditService;
    private final ApplicationEventPublisher eventPublisher;

    VerificationServiceImpl(VerificationRunRepository runRepository,
                            ClaimCheckRepository claimRepository,
                            G4VerificationEngine engine,
                            GenerationService generationService,
                            FactQueryService factQueryService,
                            AuditService auditService,
                            ApplicationEventPublisher eventPublisher) {
        this.runRepository = runRepository;
        this.claimRepository = claimRepository;
        this.engine = engine;
        this.generationService = generationService;
        this.factQueryService = factQueryService;
        this.auditService = auditService;
        this.eventPublisher = eventPublisher;
    }

    @Override
    public VerificationRunDto verifySectionVersion(UUID sectionVersionId) {
        SectionVersionDto version = generationService.findVersionById(sectionVersionId)
                .orElseThrow(() -> new IllegalArgumentException("Section version not found: " + sectionVersionId));
        return verifySectionVersion(version.organizationId(), sectionVersionId);
    }

    @Override
    public VerificationRunDto verifySectionVersion(UUID organizationId, UUID sectionVersionId) {
        long startTime = System.currentTimeMillis();
        SectionVersionDto version = generationService.findVersionById(sectionVersionId)
                .orElseThrow(() -> new IllegalArgumentException("Section version not found: " + sectionVersionId));

        VerificationRun run = new VerificationRun(organizationId, version.filingId(), sectionVersionId);
        run = runRepository.save(run);

        try {
            List<ExtractedFactDto> filingFacts = factQueryService.findByFiling(version.filingId());
            List<String> boundIdStrings = parseFactIds(version.evidenceFactIdsJson());
            List<ExtractedFactDto> boundFacts = filingFacts.stream()
                    .filter(f -> boundIdStrings.contains(f.id().toString()))
                    .toList();

            // If no explicit bound facts were passed in JSON array, fallback to using all filing facts
            if (boundFacts.isEmpty() && !filingFacts.isEmpty()) {
                boundFacts = filingFacts;
            }

            G4VerificationEngine.VerificationResult result = engine.verify(organizationId, run.getId(), version.content(), boundFacts);

            List<ClaimCheck> savedClaims = claimRepository.saveAll(result.claimChecks());
            long duration = System.currentTimeMillis() - startTime;
            run.complete(result.totalClaims(), result.passedClaims(), result.failedClaims(), duration);
            run = runRepository.save(run);

            auditService.record(AuditEntry.created(ENTITY_VERIFICATION_RUN, run.getId(),
                    "G4 verification run completed. Status: " + run.getStatus() + ", Checked: " + run.getTotalClaims() + ", Failed: " + run.getFailedClaims()));

            if (run.getFailedClaims() == 0) {
                eventPublisher.publishEvent(new VerificationPassed(
                        run.getId(),
                        organizationId,
                        version.filingId(),
                        sectionVersionId,
                        run.getTotalClaims()
                ));
            } else {
                String summary = "Failed claims: " + run.getFailedClaims() + " out of " + run.getTotalClaims();
                eventPublisher.publishEvent(new VerificationFailed(
                        run.getId(),
                        organizationId,
                        version.filingId(),
                        sectionVersionId,
                        run.getTotalClaims(),
                        run.getFailedClaims(),
                        summary
                ));
            }

            return run.toDto();
        } catch (Exception e) {
            log.error("Error during automated G4 verification run for version: " + sectionVersionId, e);
            run.markError(e.getMessage());
            runRepository.save(run);
            throw new RuntimeException("G4 verification failed to execute", e);
        }
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<VerificationRunDto> findLatestRunBySectionVersion(UUID sectionVersionId) {
        return runRepository.findFirstBySectionVersionIdOrderByExecutedAtDesc(sectionVersionId)
                .map(VerificationRun::toDto);
    }

    @Override
    @Transactional(readOnly = true)
    public List<ClaimCheckDto> findClaimsByRun(UUID verificationRunId) {
        return claimRepository.findByVerificationRunId(verificationRunId)
                .stream()
                .map(ClaimCheck::toDto)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<ClaimCheckDto> findFailedClaimsByRun(UUID verificationRunId) {
        return claimRepository.findByVerificationRunIdAndStatusNot(verificationRunId, "PASSED")
                .stream()
                .map(ClaimCheck::toDto)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<VerificationRunDto> findRunsByFiling(UUID filingId) {
        return runRepository.findByFilingIdOrderByExecutedAtDesc(filingId)
                .stream()
                .map(VerificationRun::toDto)
                .toList();
    }

    private List<String> parseFactIds(String json) {
        if (json == null || json.trim().isEmpty() || "[]".equals(json.trim())) {
            return new ArrayList<>();
        }
        try {
            return MAPPER.readValue(json, new TypeReference<List<String>>() {});
        } catch (Exception e) {
            log.warn("Failed to parse evidence_fact_ids json: {}", json);
            return new ArrayList<>();
        }
    }
}
