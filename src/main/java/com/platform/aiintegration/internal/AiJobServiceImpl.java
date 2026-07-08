package com.platform.aiintegration.internal;

import com.platform.aiintegration.api.AiJobService;
import com.platform.aiintegration.api.QueueNames;
import com.platform.aiintegration.events.AiJobCompleted;
import com.platform.aiintegration.events.AiJobFailed;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;

/**
 * Orchestrates AI job dispatch, result recording, and failure handling.
 *
 * <p>Dispatch publishes to the RabbitMQ work queue appropriate for the job type.
 * Results and failures are recorded as {@link ModelInvocation} rows; the job status
 * is updated and domain events are published via Spring's {@link ApplicationEventPublisher}
 * for in-process listeners and transactional outbox relay.
 */
@Service
class AiJobServiceImpl implements AiJobService {

    private static final Logger log = LoggerFactory.getLogger(AiJobServiceImpl.class);

    /** Maximum retries before a job is dead-lettered. */
    private static final int MAX_RETRIES = 3;

    private final AiJobRepository jobRepository;
    private final ModelInvocationRepository invocationRepository;
    private final RabbitTemplate rabbitTemplate;
    private final ApplicationEventPublisher eventPublisher;

    AiJobServiceImpl(AiJobRepository jobRepository,
                     ModelInvocationRepository invocationRepository,
                     RabbitTemplate rabbitTemplate,
                     ApplicationEventPublisher eventPublisher) {
        this.jobRepository = jobRepository;
        this.invocationRepository = invocationRepository;
        this.rabbitTemplate = rabbitTemplate;
        this.eventPublisher = eventPublisher;
    }

    @Override
    @Transactional
    public AiJobDto dispatch(DispatchJobCommand cmd) {
        Objects.requireNonNull(cmd, "cmd");
        Objects.requireNonNull(cmd.organizationId(), "organizationId");
        Objects.requireNonNull(cmd.filingId(), "filingId");
        Objects.requireNonNull(cmd.jobType(), "jobType");

        AiJob job = new AiJob(
                cmd.organizationId(), cmd.filingId(), cmd.jobType(),
                cmd.sourceDocumentId(), cmd.promptVersionId()
        );
        jobRepository.save(job);

        String routingKey = resolveRoutingKey(cmd.jobType());
        rabbitTemplate.convertAndSend(QueueNames.TOPIC_EXCHANGE, routingKey, job.getId().toString());

        log.info("Dispatched AI job {} [type={}, filing={}]", job.getId(), cmd.jobType(), cmd.filingId());
        return job.toDto();
    }

    @Override
    @Transactional
    public void handleResult(UUID jobId, String resultPayload, String modelName,
                             String modelVersion, int inputTokens, int outputTokens,
                             int latencyMs, long costMicrocents) {
        AiJob job = jobRepository.findById(jobId)
                .orElseThrow(() -> new IllegalArgumentException("AI job not found: " + jobId));

        ModelInvocation invocation = ModelInvocation.success(
                jobId, modelName, modelVersion, job.getPromptVersionId(),
                inputTokens, outputTokens, latencyMs, costMicrocents
        );
        invocationRepository.save(invocation);

        job.markCompleted(resultPayload);
        jobRepository.save(job);

        eventPublisher.publishEvent(new AiJobCompleted(
                jobId, job.getOrganizationId(), job.getFilingId(),
                job.getJobType().name(), job.getSourceDocumentId()
        ));

        log.info("AI job {} completed [model={}, tokens={}/{}]",
                jobId, modelName, inputTokens, outputTokens);
    }

    @Override
    @Transactional
    public void handleFailure(UUID jobId, String errorMessage, String modelName, int latencyMs) {
        AiJob job = jobRepository.findById(jobId)
                .orElseThrow(() -> new IllegalArgumentException("AI job not found: " + jobId));

        ModelInvocation invocation = ModelInvocation.failure(jobId, modelName, latencyMs, errorMessage);
        invocationRepository.save(invocation);

        job.incrementRetryCount();

        if (job.getRetryCount() >= MAX_RETRIES) {
            job.markDeadLettered(errorMessage);
            jobRepository.save(job);

            eventPublisher.publishEvent(new AiJobFailed(
                    jobId, job.getOrganizationId(), job.getFilingId(),
                    job.getJobType().name(), job.getSourceDocumentId(), errorMessage
            ));
            log.warn("AI job {} dead-lettered after {} retries [error={}]",
                    jobId, job.getRetryCount(), errorMessage);
        } else {
            job.markFailed(errorMessage);
            jobRepository.save(job);

            // Re-dispatch for retry via the same work queue.
            String routingKey = resolveRoutingKey(job.getJobType());
            rabbitTemplate.convertAndSend(QueueNames.TOPIC_EXCHANGE, routingKey, jobId.toString());

            log.info("AI job {} retry {}/{} [error={}]",
                    jobId, job.getRetryCount(), MAX_RETRIES, errorMessage);
        }
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<AiJobDto> findById(UUID jobId) {
        return jobRepository.findById(jobId).map(AiJob::toDto);
    }

    @Override
    @Transactional(readOnly = true)
    public List<AiJobDto> findByDocument(UUID sourceDocumentId) {
        return jobRepository.findBySourceDocumentId(sourceDocumentId)
                .stream()
                .map(AiJob::toDto)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<AiJobDto> getPendingJobs() {
        return jobRepository.findTop10ByStatusOrderByDispatchedAtAsc("DISPATCHED")
                .stream()
                .map(AiJob::toDto)
                .toList();
    }

    private static String resolveRoutingKey(JobType jobType) {
        return switch (jobType) {
            case CLASSIFY -> "ai.classify.dispatch";
            case EXTRACT, CLAIM_EXTRACT -> "ai.extract.dispatch";
            case EMBED -> "ai.embed.dispatch";
            case NARRATE -> "ai.narrate.dispatch";
        };
    }
}
