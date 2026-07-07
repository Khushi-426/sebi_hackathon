package com.platform.aiintegration.internal;

import com.platform.aiintegration.api.PromptVersionService.PromptVersionDto;
import com.platform.shared.id.Uuid7;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import org.hibernate.annotations.CreationTimestamp;

import java.time.Instant;
import java.util.UUID;

/**
 * An immutable, content-addressed prompt template (design §11).
 *
 * <p>No version or updatedAt columns — prompt versions are append-only. Once persisted,
 * the content and its SHA-256 hash never change; new versions replace old ones by flipping
 * the {@code active} flag.
 */
@Entity
@Table(name = "prompt_version")
class PromptVersion {

    @Id
    @Column(name = "id", nullable = false, updatable = false)
    private UUID id = Uuid7.next();

    @Column(name = "name", nullable = false, updatable = false, length = 128)
    private String name;

    @Column(name = "prompt_type", nullable = false, updatable = false, length = 64)
    private String promptType;

    @Column(name = "content", nullable = false, updatable = false, columnDefinition = "text")
    private String content;

    @Column(name = "content_hash", nullable = false, updatable = false, length = 64)
    private String contentHash;

    @Column(name = "doc_type", updatable = false, length = 64)
    private String docType;

    @Column(name = "active", nullable = false)
    private boolean active;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    protected PromptVersion() {
    }

    PromptVersion(String name, String promptType, String content, String contentHash,
                  String docType) {
        this.name = name;
        this.promptType = promptType;
        this.content = content;
        this.contentHash = contentHash;
        this.docType = docType;
        this.active = true;
    }

    // ── Getters ────────────────────────────────────────────────────────────────

    UUID getId() {
        return id;
    }

    String getName() {
        return name;
    }

    String getPromptType() {
        return promptType;
    }

    String getContent() {
        return content;
    }

    String getContentHash() {
        return contentHash;
    }

    String getDocType() {
        return docType;
    }

    boolean isActive() {
        return active;
    }

    Instant getCreatedAt() {
        return createdAt;
    }

    void deactivate() {
        this.active = false;
    }

    // ── DTO projection ─────────────────────────────────────────────────────────

    PromptVersionDto toDto() {
        return new PromptVersionDto(
                id, name, promptType, content, contentHash, docType, active, createdAt
        );
    }
}
