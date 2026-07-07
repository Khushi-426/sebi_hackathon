package com.platform.aiintegration.api;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Manages the immutable prompt/schema version registry (design §11).
 *
 * <p>Every prompt sent to an LLM is content-addressed: the SHA-256 hash of the template text
 * is stored alongside the prompt so that any model invocation can be traced back to the exact
 * wording that produced its output.
 */
public interface PromptVersionService {

    /** Create an immutable prompt version. The content hash is computed automatically. */
    PromptVersionDto create(String name, String promptType, String content, String docType);

    Optional<PromptVersionDto> findById(UUID id);

    /** Find the currently-active prompt version for a given name and document type. */
    Optional<PromptVersionDto> findActiveByNameAndDocType(String name, String docType);

    /** List all prompt versions (active or not) for a document type. */
    List<PromptVersionDto> findByDocType(String docType);

    record PromptVersionDto(
            UUID id,
            String name,
            String promptType,
            String content,
            String contentHash,
            String docType,
            boolean active,
            Instant createdAt
    ) {
    }
}
