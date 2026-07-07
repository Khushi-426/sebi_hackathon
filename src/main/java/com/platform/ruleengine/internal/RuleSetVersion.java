package com.platform.ruleengine.internal;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.platform.ruleengine.api.RuleSetVersionDto;
import com.platform.shared.domain.BaseEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import jakarta.persistence.Transient;

import java.time.Instant;
import java.time.LocalDate;
import java.util.Collections;
import java.util.List;
import java.util.UUID;

@Entity
@Table(name = "rule_set_version")
class RuleSetVersion extends BaseEntity {

    private static final ObjectMapper MAPPER = new ObjectMapper();

    @Column(name = "name", nullable = false, unique = true, length = 128)
    private String name;

    @Column(name = "exchange_scope", nullable = false, length = 32)
    private String exchangeScope;

    @Column(name = "effective_date", nullable = false)
    private LocalDate effectiveDate;

    @Column(name = "rule_ids", nullable = false, columnDefinition = "jsonb")
    private String ruleIdsJson;

    @Column(name = "status", nullable = false, length = 32)
    private String status;

    @Column(name = "published_by")
    private UUID publishedBy;

    @Column(name = "published_at")
    private Instant publishedAt;

    @Column(name = "deleted_at")
    private Instant deletedAt;

    protected RuleSetVersion() {
        // JPA
    }

    RuleSetVersion(String name, String exchangeScope, LocalDate effectiveDate, List<UUID> ruleIds, String status) {
        this.name = name;
        this.exchangeScope = exchangeScope;
        this.effectiveDate = effectiveDate;
        this.ruleIdsJson = serialize(ruleIds);
        this.status = status;
    }

    String getName() {
        return name;
    }

    String getExchangeScope() {
        return exchangeScope;
    }

    LocalDate getEffectiveDate() {
        return effectiveDate;
    }

    String getRuleIdsJson() {
        return ruleIdsJson;
    }

    List<UUID> getRuleIds() {
        return deserialize(ruleIdsJson);
    }

    String getStatus() {
        return status;
    }

    void setStatus(String status) {
        this.status = status;
    }

    UUID getPublishedBy() {
        return publishedBy;
    }

    void setPublishedBy(UUID publishedBy) {
        this.publishedBy = publishedBy;
    }

    Instant getPublishedAt() {
        return publishedAt;
    }

    void setPublishedAt(Instant publishedAt) {
        this.publishedAt = publishedAt;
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

    RuleSetVersionDto toDto() {
        return new RuleSetVersionDto(
                getId(),
                name,
                exchangeScope,
                effectiveDate,
                getRuleIds(),
                status,
                publishedBy,
                publishedAt,
                getCreatedAt()
        );
    }
}
