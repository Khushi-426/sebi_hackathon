package com.platform.aiintegration.internal;

import com.platform.shared.id.Uuid7;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import org.hibernate.annotations.CreationTimestamp;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

/**
 * Immutable, append-only record of a single LLM invocation — tokens, cost, latency, status.
 *
 * <p>Every call to any model is recorded here for cost analytics, billing reconciliation,
 * and compliance audit trails. Rows are never updated or deleted.
 */
@Entity
@Table(name = "model_invocation")
class ModelInvocation {

    @Id
    @Column(name = "id", nullable = false, updatable = false)
    private UUID id = Uuid7.next();

    @Column(name = "ai_job_id", nullable = false, updatable = false)
    private UUID aiJobId;

    @Column(name = "model_name", nullable = false, updatable = false, length = 64)
    private String modelName;

    @Column(name = "model_version", updatable = false, length = 64)
    private String modelVersion;

    @Column(name = "prompt_version_id", updatable = false)
    private UUID promptVersionId;

    @Column(name = "input_tokens", nullable = false, updatable = false)
    private int inputTokens;

    @Column(name = "output_tokens", nullable = false, updatable = false)
    private int outputTokens;

    @Column(name = "latency_ms", nullable = false, updatable = false)
    private int latencyMs;

    @Column(name = "cost_microcents", nullable = false, updatable = false)
    private long costMicrocents;

    @Column(name = "temperature", updatable = false, precision = 4, scale = 2)
    private BigDecimal temperature;

    @Column(name = "response_status", nullable = false, updatable = false, length = 32)
    private String responseStatus;

    @Column(name = "error_detail", updatable = false, length = 2048)
    private String errorDetail;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    protected ModelInvocation() {
    }

    // ── Static factories ───────────────────────────────────────────────────────

    static ModelInvocation success(UUID aiJobId, String modelName, String modelVersion,
                                   UUID promptVersionId, int inputTokens, int outputTokens,
                                   int latencyMs, long costMicrocents) {
        ModelInvocation inv = new ModelInvocation();
        inv.aiJobId = aiJobId;
        inv.modelName = modelName;
        inv.modelVersion = modelVersion;
        inv.promptVersionId = promptVersionId;
        inv.inputTokens = inputTokens;
        inv.outputTokens = outputTokens;
        inv.latencyMs = latencyMs;
        inv.costMicrocents = costMicrocents;
        inv.responseStatus = "SUCCESS";
        return inv;
    }

    static ModelInvocation failure(UUID aiJobId, String modelName, int latencyMs,
                                   String errorDetail) {
        ModelInvocation inv = new ModelInvocation();
        inv.aiJobId = aiJobId;
        inv.modelName = modelName;
        inv.inputTokens = 0;
        inv.outputTokens = 0;
        inv.latencyMs = latencyMs;
        inv.costMicrocents = 0;
        inv.responseStatus = "ERROR";
        inv.errorDetail = errorDetail;
        return inv;
    }

    // ── Getters ────────────────────────────────────────────────────────────────

    UUID getId() {
        return id;
    }

    UUID getAiJobId() {
        return aiJobId;
    }

    String getModelName() {
        return modelName;
    }

    String getModelVersion() {
        return modelVersion;
    }

    UUID getPromptVersionId() {
        return promptVersionId;
    }

    int getInputTokens() {
        return inputTokens;
    }

    int getOutputTokens() {
        return outputTokens;
    }

    int getLatencyMs() {
        return latencyMs;
    }

    long getCostMicrocents() {
        return costMicrocents;
    }

    BigDecimal getTemperature() {
        return temperature;
    }

    String getResponseStatus() {
        return responseStatus;
    }

    String getErrorDetail() {
        return errorDetail;
    }

    Instant getCreatedAt() {
        return createdAt;
    }
}
