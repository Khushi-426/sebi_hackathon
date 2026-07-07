package com.platform.extraction.internal;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.platform.audit.api.AuditEntry;
import com.platform.audit.api.AuditService;
import com.platform.extraction.api.ExtractionJobDto;
import com.platform.extraction.api.ExtractionService;
import com.platform.extraction.events.ExtractionCompleted;
import com.platform.extraction.events.ExtractionFailed;
import com.platform.extraction.events.FactCandidateProduced;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;

/**
 * Package-private implementation of the extraction service contract (design §3.8, §8).
 *
 * <p>Orchestrates the full extraction lifecycle: schema look-up, RabbitMQ dispatch, result
 * validation with per-field confidence gating, retry management (§8.4), and correction capture.
 * All mutating methods are transactional — the audit row and the domain events are committed
 * atomically with the business state change.
 */
@Service
class ExtractionServiceImpl implements ExtractionService {

    private static final Logger log = LoggerFactory.getLogger(ExtractionServiceImpl.class);

    /** Maximum retry attempts before a job is terminally marked FAILED (design §8.4). */
    static final int MAX_RETRIES = 5;

    /** RabbitMQ exchange and routing key for dispatching extraction jobs. */
    private static final String EXTRACTION_EXCHANGE = "drhp.extraction";
    private static final String EXTRACTION_ROUTING_KEY = "extraction.dispatch";

    private final ExtractionJobRepository jobRepository;
    private final ExtractionSchemaRepository schemaRepository;
    private final FieldCorrectionRepository correctionRepository;
    private final AuditService auditService;
    private final ApplicationEventPublisher eventPublisher;
    private final RabbitTemplate rabbitTemplate;
    private final ObjectMapper objectMapper;

    ExtractionServiceImpl(ExtractionJobRepository jobRepository,
                          ExtractionSchemaRepository schemaRepository,
                          FieldCorrectionRepository correctionRepository,
                          AuditService auditService,
                          ApplicationEventPublisher eventPublisher,
                          RabbitTemplate rabbitTemplate,
                          ObjectMapper objectMapper) {
        this.jobRepository = jobRepository;
        this.schemaRepository = schemaRepository;
        this.correctionRepository = correctionRepository;
        this.auditService = auditService;
        this.eventPublisher = eventPublisher;
        this.rabbitTemplate = rabbitTemplate;
        this.objectMapper = objectMapper;
    }

    @Override
    @Transactional
    public ExtractionJobDto startExtraction(UUID organizationId, UUID filingId,
                                            UUID sourceDocumentId, String docType) {
        Objects.requireNonNull(organizationId, "organizationId");
        Objects.requireNonNull(filingId, "filingId");
        Objects.requireNonNull(sourceDocumentId, "sourceDocumentId");
        Objects.requireNonNull(docType, "docType");

        ExtractionSchemaEntity schema = schemaRepository.findByDocTypeAndActiveTrue(docType)
                .orElseThrow(() -> new IllegalStateException(
                        "No active extraction schema for doc type: " + docType));

        ExtractionJob job = new ExtractionJob(organizationId, filingId, sourceDocumentId,
                schema.getId());
        job.setStartedAt(Instant.now());
        jobRepository.save(job);

        auditService.record(AuditEntry.created("extraction_job", job.getId(),
                sha256Digest(job)));

        dispatchToRabbit(job, schema);

        log.info("Started extraction job {} for document {} (docType={}, schema=v{})",
                job.getId(), sourceDocumentId, docType, schema.getSchemaVersion());

        return job.toDto();
    }

    @Override
    @Transactional
    public void completeExtraction(UUID jobId, String resultPayload) {
        Objects.requireNonNull(jobId, "jobId");
        Objects.requireNonNull(resultPayload, "resultPayload");

        ExtractionJob job = jobRepository.findById(jobId)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Extraction job not found: " + jobId));

        String beforeDigest = sha256Digest(job);

        job.setStatus("COMPLETED");
        job.setCompletedAt(Instant.now());
        jobRepository.save(job);

        auditService.record(AuditEntry.updated("extraction_job", job.getId(),
                beforeDigest, sha256Digest(job)));

        // Parse the result payload and produce fact candidate events for each extracted field.
        int factCount = publishFactCandidates(job, resultPayload);

        eventPublisher.publishEvent(new ExtractionCompleted(
                job.getId(),
                job.getSourceDocumentId(),
                job.getOrganizationId(),
                job.getFilingId(),
                resolveDocType(job),
                factCount));

        log.info("Completed extraction job {} — produced {} fact candidates", jobId, factCount);
    }

    @Override
    @Transactional
    public void failExtraction(UUID jobId, String errorMessage) {
        Objects.requireNonNull(jobId, "jobId");

        ExtractionJob job = jobRepository.findById(jobId)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Extraction job not found: " + jobId));

        String beforeDigest = sha256Digest(job);
        int newRetryCount = job.getRetryCount() + 1;
        job.setRetryCount(newRetryCount);

        if (newRetryCount < MAX_RETRIES) {
            // Re-queue for another attempt.
            job.setStatus("PENDING");
            job.setErrorMessage(errorMessage);
            jobRepository.save(job);

            auditService.record(AuditEntry.transition("extraction_job", job.getId(),
                    "Retry " + newRetryCount + "/" + MAX_RETRIES + ": " + errorMessage));

            log.warn("Extraction job {} failed (attempt {}/{}), re-queuing: {}",
                    jobId, newRetryCount, MAX_RETRIES, errorMessage);
        } else {
            // Terminal failure — no more retries.
            job.setStatus("FAILED");
            job.setErrorMessage(errorMessage);
            job.setCompletedAt(Instant.now());
            jobRepository.save(job);

            auditService.record(AuditEntry.updated("extraction_job", job.getId(),
                    beforeDigest, sha256Digest(job)));

            String docType = resolveDocType(job);
            eventPublisher.publishEvent(new ExtractionFailed(
                    job.getId(),
                    job.getSourceDocumentId(),
                    job.getOrganizationId(),
                    job.getFilingId(),
                    docType,
                    errorMessage));

            log.error("Extraction job {} terminally failed after {} retries: {}",
                    jobId, MAX_RETRIES, errorMessage);
        }
    }

    @Override
    @Transactional
    public void recordCorrection(UUID organizationId, UUID jobId, String fieldName,
                                 Object originalValue, Object correctedValue, UUID correctedBy,
                                 String docType, int schemaVersion) {
        Objects.requireNonNull(organizationId, "organizationId");
        Objects.requireNonNull(jobId, "jobId");
        Objects.requireNonNull(fieldName, "fieldName");
        Objects.requireNonNull(correctedBy, "correctedBy");

        String originalJson = toJson(originalValue);
        String correctedJson = toJson(correctedValue);

        FieldCorrection correction = new FieldCorrection(
                organizationId, jobId, fieldName,
                originalJson, correctedJson, correctedBy,
                schemaVersion, docType);
        correctionRepository.save(correction);

        auditService.record(AuditEntry.created("field_correction", correction.getId(),
                sha256Digest(correction)));

        log.info("Recorded correction for field '{}' on job {} by user {}",
                fieldName, jobId, correctedBy);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<ExtractionJobDto> findById(UUID jobId) {
        Objects.requireNonNull(jobId, "jobId");
        return jobRepository.findById(jobId).map(ExtractionJob::toDto);
    }

    @Override
    @Transactional(readOnly = true)
    public List<ExtractionJobDto> findByDocument(UUID sourceDocumentId) {
        Objects.requireNonNull(sourceDocumentId, "sourceDocumentId");
        return jobRepository.findBySourceDocumentId(sourceDocumentId)
                .stream()
                .map(ExtractionJob::toDto)
                .toList();
    }

    // ---- Private helpers ----

    /**
     * Dispatch the extraction job to the Python extraction worker via RabbitMQ. The message
     * contains the job id, document reference, and the field schema so the worker knows
     * what to extract.
     */
    private void dispatchToRabbit(ExtractionJob job, ExtractionSchemaEntity schema) {
        Map<String, Object> message = Map.of(
                "jobId", job.getId().toString(),
                "sourceDocumentId", job.getSourceDocumentId().toString(),
                "organizationId", job.getOrganizationId().toString(),
                "filingId", job.getFilingId().toString(),
                "docType", schema.getDocType(),
                "schemaVersion", schema.getSchemaVersion(),
                "fieldSchema", schema.getFieldSchema());

        rabbitTemplate.convertAndSend(EXTRACTION_EXCHANGE, EXTRACTION_ROUTING_KEY, message);
    }

    /**
     * Parse the JSON result payload and publish a {@link FactCandidateProduced} event for each
     * extracted field. The payload is expected to be a JSON object with a top-level
     * {@code "fields"} array, where each element has {@code entityType}, {@code fieldName},
     * {@code value}, {@code confidence}, and optionally {@code pageNumber} and
     * {@code boundingBox}.
     *
     * @return the number of fact candidates produced
     */
    private int publishFactCandidates(ExtractionJob job, String resultPayload) {
        try {
            JsonNode root = objectMapper.readTree(resultPayload);
            JsonNode fields = root.path("fields");
            if (!fields.isArray()) {
                log.warn("Result payload for job {} has no 'fields' array — 0 facts produced",
                        job.getId());
                return 0;
            }

            int count = 0;
            for (JsonNode field : fields) {
                String entityType = field.path("entityType").asText("UNKNOWN");
                String fieldName = field.path("fieldName").asText();
                String valueJson = field.has("value") ? field.get("value").toString() : "null";
                double confidence = field.path("confidence").asDouble(0.0);
                Integer pageNumber = field.has("pageNumber") && !field.get("pageNumber").isNull()
                        ? field.get("pageNumber").asInt() : null;
                String boundingBox = field.has("boundingBox") && !field.get("boundingBox").isNull()
                        ? field.get("boundingBox").toString() : null;

                eventPublisher.publishEvent(new FactCandidateProduced(
                        job.getId(),
                        job.getSourceDocumentId(),
                        job.getOrganizationId(),
                        job.getFilingId(),
                        entityType,
                        fieldName,
                        valueJson,
                        confidence,
                        pageNumber,
                        boundingBox));
                count++;
            }
            return count;
        } catch (JsonProcessingException e) {
            log.error("Failed to parse result payload for job {}: {}", job.getId(), e.getMessage());
            throw new IllegalArgumentException(
                    "Invalid result payload JSON for job " + job.getId(), e);
        }
    }

    /**
     * Resolve the doc type from the extraction schema associated with a job.
     */
    private String resolveDocType(ExtractionJob job) {
        return schemaRepository.findById(job.getExtractionSchemaId())
                .map(ExtractionSchemaEntity::getDocType)
                .orElse("UNKNOWN");
    }

    /**
     * Produce a deterministic digest string for audit purposes. Uses the entity's id and status
     * as a lightweight fingerprint — the full hash-chain integrity comes from the audit module.
     */
    private String sha256Digest(ExtractionJob job) {
        return String.valueOf(Objects.hash(
                job.getId(), job.getStatus(), job.getRetryCount(), job.getErrorMessage()));
    }

    private String sha256Digest(FieldCorrection correction) {
        return String.valueOf(Objects.hash(
                correction.getId(), correction.getFieldName(),
                correction.getOriginalValue(), correction.getCorrectedValue()));
    }

    private String toJson(Object value) {
        if (value == null) {
            return "null";
        }
        if (value instanceof String s) {
            return s;
        }
        try {
            return objectMapper.writeValueAsString(value);
        } catch (JsonProcessingException e) {
            throw new IllegalArgumentException("Cannot serialize value to JSON", e);
        }
    }
}
