package com.platform.ruleengine.internal;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.platform.ruleengine.api.RuleEvaluationDto;
import com.platform.shared.domain.TenantScopedEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;

import java.time.Instant;
import java.util.Collections;
import java.util.List;
import java.util.UUID;

@Entity
@Table(name = "rule_evaluation")
class RuleEvaluation extends TenantScopedEntity {

    private static final ObjectMapper MAPPER = new ObjectMapper();

    @Column(name = "filing_id", nullable = false)
    private UUID filingId;

    @Column(name = "rule_id", nullable = false)
    private UUID ruleId;

    @Column(name = "rule_set_version_id", nullable = false)
    private UUID ruleSetVersionId;

    @Column(name = "status", nullable = false, length = 32)
    private String status;

    @Column(name = "evidence_fact_ids", nullable = false, columnDefinition = "jsonb")
    private String evidenceFactIdsJson;

    @Column(name = "input_snapshot", nullable = false, columnDefinition = "jsonb")
    private String inputSnapshot;

    @Column(name = "evaluated_at", nullable = false)
    private Instant evaluatedAt;

    @Column(name = "engine_version", nullable = false, length = 32)
    private String engineVersion;

    @Column(name = "failure_reason", length = 1024)
    private String failureReason;

    @Column(name = "deleted_at")
    private Instant deletedAt;

    protected RuleEvaluation() {
        // JPA
    }

    RuleEvaluation(UUID organizationId, UUID filingId, UUID ruleId, UUID ruleSetVersionId,
                   String status, List<UUID> evidenceFactIds, String inputSnapshot,
                   Instant evaluatedAt, String engineVersion, String failureReason) {
        setOrganizationId(organizationId);
        this.filingId = filingId;
        this.ruleId = ruleId;
        this.ruleSetVersionId = ruleSetVersionId;
        this.status = status;
        this.evidenceFactIdsJson = serialize(evidenceFactIds);
        this.inputSnapshot = inputSnapshot != null ? inputSnapshot : "{}";
        this.evaluatedAt = evaluatedAt;
        this.engineVersion = engineVersion;
        this.failureReason = failureReason;
    }

    UUID getFilingId() {
        return filingId;
    }

    UUID getRuleId() {
        return ruleId;
    }

    UUID getRuleSetVersionId() {
        return ruleSetVersionId;
    }

    String getStatus() {
        return status;
    }

    List<UUID> getEvidenceFactIds() {
        return deserialize(evidenceFactIdsJson);
    }

    String getInputSnapshot() {
        return inputSnapshot;
    }

    Instant getEvaluatedAt() {
        return evaluatedAt;
    }

    String getEngineVersion() {
        return engineVersion;
    }

    String getFailureReason() {
        return failureReason;
    }

    Instant getDeletedAt() {
        return deletedAt;
    }

    void setDeletedAt(Instant deletedAt) {
        this.deletedAt = deletedAt;
    }

    private static String serialize(List<UUID> ids) {
        try {
            return MAPPER.writeValueAsString(ids != null ? ids : Collections.emptyList());
        } catch (Exception e) {
            return "[]";
        }
    }

    private static List<UUID> deserialize(String json) {
        try {
            return MAPPER.readValue(json != null ? json : "[]", new TypeReference<List<UUID>>() {});
        } catch (Exception e) {
            return Collections.emptyList();
        }
    }

    RuleEvaluationDto toDto(String ruleCode) {
        return new RuleEvaluationDto(
                getId(),
                getOrganizationId(),
                filingId,
                ruleId,
                ruleCode,
                ruleSetVersionId,
                status,
                getEvidenceFactIds(),
                inputSnapshot,
                evaluatedAt,
                engineVersion,
                failureReason
        );
    }
}
