package com.platform.issuer.internal;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.platform.issuer.api.QuestionnaireResponseDto;
import com.platform.shared.domain.TenantScopedEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;

import java.time.Instant;
import java.util.Collections;
import java.util.Map;
import java.util.UUID;

@Entity
@Table(name = "questionnaire_response")
public class QuestionnaireResponse extends TenantScopedEntity {

    private static final ObjectMapper MAPPER = new ObjectMapper();

    @Column(name = "filing_id", nullable = false)
    private UUID filingId;

    @Column(name = "issuer_id", nullable = false)
    private UUID issuerId;

    @Column(name = "definition_code", nullable = false, length = 64)
    private String definitionCode;

    @Column(name = "answers_json", nullable = false, columnDefinition = "jsonb")
    private String answersJson;

    @Column(name = "submitted_by")
    private UUID submittedBy;

    @Column(name = "submitted_at", nullable = false)
    private Instant submittedAt;

    protected QuestionnaireResponse() {}

    public QuestionnaireResponse(UUID organizationId, UUID filingId, UUID issuerId, String definitionCode,
                                 Map<String, String> answers, UUID submittedBy) {
        setOrganizationId(organizationId);
        this.filingId = filingId;
        this.issuerId = issuerId;
        this.definitionCode = definitionCode;
        this.answersJson = serialize(answers);
        this.submittedBy = submittedBy;
        this.submittedAt = Instant.now();
    }

    Map<String, String> answers() {
        try {
            return MAPPER.readValue(answersJson, new TypeReference<Map<String, String>>() {});
        } catch (Exception e) {
            return Collections.emptyMap();
        }
    }

    private static String serialize(Map<String, String> answers) {
        try {
            return MAPPER.writeValueAsString(answers != null ? answers : Collections.emptyMap());
        } catch (Exception e) {
            return "{}";
        }
    }

    QuestionnaireResponseDto toDto() {
        return new QuestionnaireResponseDto(getId(), getOrganizationId(), filingId, issuerId,
                definitionCode, answers(), submittedBy, submittedAt);
    }

    UUID getFilingId() { return filingId; }
}
