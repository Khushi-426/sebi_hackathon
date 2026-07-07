package com.platform.ruleengine.internal;

import com.platform.ruleengine.api.RuleDto;
import com.platform.shared.domain.BaseEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;

import java.time.Instant;
import java.time.LocalDate;

@Entity
@Table(name = "rule")
class Rule extends BaseEntity {

    @Column(name = "rule_code", nullable = false, length = 64)
    private String ruleCode;

    @Column(name = "exchange_scope", nullable = false, length = 32)
    private String exchangeScope;

    @Column(name = "category", nullable = false, length = 32)
    private String category;

    @Column(name = "severity", nullable = false, length = 32)
    private String severity;

    @Column(name = "effective_from", nullable = false)
    private LocalDate effectiveFrom;

    @Column(name = "effective_to")
    private LocalDate effectiveTo;

    @Column(name = "citation", nullable = false, length = 256)
    private String citation;

    @Column(name = "requirement_text", nullable = false, columnDefinition = "text")
    private String requirementText;

    @Column(name = "condition_logic", nullable = false, columnDefinition = "jsonb")
    private String conditionLogic;

    @Column(name = "priority", nullable = false)
    private int priority;

    @Column(name = "min_fact_status", nullable = false, length = 32)
    private String minFactStatus;

    @Column(name = "deleted_at")
    private Instant deletedAt;

    protected Rule() {
        // JPA
    }

    Rule(String ruleCode, String exchangeScope, String category, String severity,
         LocalDate effectiveFrom, LocalDate effectiveTo, String citation,
         String requirementText, String conditionLogic, int priority, String minFactStatus) {
        this.ruleCode = ruleCode;
        this.exchangeScope = exchangeScope;
        this.category = category;
        this.severity = severity;
        this.effectiveFrom = effectiveFrom;
        this.effectiveTo = effectiveTo;
        this.citation = citation;
        this.requirementText = requirementText;
        this.conditionLogic = conditionLogic;
        this.priority = priority;
        this.minFactStatus = minFactStatus != null ? minFactStatus : "USER_CONFIRMED";
    }

    String getRuleCode() {
        return ruleCode;
    }

    String getExchangeScope() {
        return exchangeScope;
    }

    String getCategory() {
        return category;
    }

    String getSeverity() {
        return severity;
    }

    LocalDate getEffectiveFrom() {
        return effectiveFrom;
    }

    LocalDate getEffectiveTo() {
        return effectiveTo;
    }

    void setEffectiveTo(LocalDate effectiveTo) {
        this.effectiveTo = effectiveTo;
    }

    String getCitation() {
        return citation;
    }

    String getRequirementText() {
        return requirementText;
    }

    String getConditionLogic() {
        return conditionLogic;
    }

    int getPriority() {
        return priority;
    }

    String getMinFactStatus() {
        return minFactStatus;
    }

    Instant getDeletedAt() {
        return deletedAt;
    }

    void setDeletedAt(Instant deletedAt) {
        this.deletedAt = deletedAt;
    }

    RuleDto toDto() {
        return new RuleDto(
                getId(),
                ruleCode,
                exchangeScope,
                category,
                severity,
                effectiveFrom,
                effectiveTo,
                citation,
                requirementText,
                conditionLogic,
                priority,
                minFactStatus,
                getCreatedAt()
        );
    }
}
