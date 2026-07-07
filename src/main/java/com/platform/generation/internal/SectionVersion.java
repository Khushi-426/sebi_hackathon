package com.platform.generation.internal;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.platform.generation.api.SectionVersionDto;
import com.platform.shared.id.Uuid7;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import org.hibernate.annotations.CreationTimestamp;

import java.time.Instant;
import java.util.Collections;
import java.util.List;
import java.util.UUID;

@Entity
@Table(name = "section_version")
public class SectionVersion {

    private static final ObjectMapper MAPPER = new ObjectMapper();

    @Id
    @Column(name = "id", nullable = false, updatable = false)
    private UUID id = Uuid7.next();

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    @Column(name = "organization_id", nullable = false, updatable = false)
    private UUID organizationId;

    @Column(name = "filing_id", nullable = false, updatable = false)
    private UUID filingId;

    @Column(name = "draft_section_id", nullable = false, updatable = false)
    private UUID draftSectionId;

    @Column(name = "version_number", nullable = false, updatable = false)
    private int versionNumber;

    @Column(name = "content", nullable = false, columnDefinition = "text", updatable = false)
    private String content;

    @Column(name = "content_hash", nullable = false, length = 64, updatable = false)
    private String contentHash;

    @Column(name = "evidence_fact_ids", nullable = false, columnDefinition = "jsonb", updatable = false)
    private String evidenceFactIdsJson = "[]";

    @Column(name = "prompt_version_id", updatable = false)
    private UUID promptVersionId;

    @Column(name = "created_by", nullable = false, length = 64, updatable = false)
    private String createdBy;

    protected SectionVersion() {
        // JPA
    }

    public SectionVersion(UUID organizationId, UUID filingId, UUID draftSectionId, int versionNumber,
                          String content, String contentHash, List<UUID> evidenceFactIds, UUID promptVersionId, String createdBy) {
        this.organizationId = organizationId;
        this.filingId = filingId;
        this.draftSectionId = draftSectionId;
        this.versionNumber = versionNumber;
        this.content = content;
        this.contentHash = contentHash;
        try {
            this.evidenceFactIdsJson = MAPPER.writeValueAsString(evidenceFactIds == null ? Collections.emptyList() : evidenceFactIds);
        } catch (JsonProcessingException e) {
            this.evidenceFactIdsJson = "[]";
        }
        this.promptVersionId = promptVersionId;
        this.createdBy = createdBy;
    }

    public SectionVersionDto toDto() {
        return new SectionVersionDto(
                id,
                organizationId,
                filingId,
                draftSectionId,
                versionNumber,
                content,
                contentHash,
                evidenceFactIdsJson,
                promptVersionId,
                createdBy,
                createdAt
        );
    }

    public UUID getId() {
        return id;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public UUID getOrganizationId() {
        return organizationId;
    }

    public UUID getFilingId() {
        return filingId;
    }

    public UUID getDraftSectionId() {
        return draftSectionId;
    }

    public int getVersionNumber() {
        return versionNumber;
    }

    public String getContent() {
        return content;
    }

    public String getContentHash() {
        return contentHash;
    }

    public String getEvidenceFactIdsJson() {
        return evidenceFactIdsJson;
    }

    public UUID getPromptVersionId() {
        return promptVersionId;
    }

    public String getCreatedBy() {
        return createdBy;
    }
}
