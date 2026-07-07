package com.platform.aiintegration.internal;

import com.platform.aiintegration.api.PromptVersionService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.HexFormat;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;

/**
 * Manages the immutable prompt-version registry.
 *
 * <p>Each prompt version is content-addressed: the SHA-256 hash of the template text is
 * stored alongside the prompt so that any model invocation can be traced back to the exact
 * wording that produced its output.
 */
@Service
class PromptVersionServiceImpl implements PromptVersionService {

    private static final Logger log = LoggerFactory.getLogger(PromptVersionServiceImpl.class);

    private final PromptVersionRepository repository;

    PromptVersionServiceImpl(PromptVersionRepository repository) {
        this.repository = repository;
    }

    @Override
    @Transactional
    public PromptVersionDto create(String name, String promptType, String content, String docType) {
        Objects.requireNonNull(name, "name");
        Objects.requireNonNull(promptType, "promptType");
        Objects.requireNonNull(content, "content");

        String contentHash = sha256(content);

        // Deactivate any existing active version for the same name + docType.
        repository.findByNameAndDocTypeAndActiveTrue(name, docType)
                .ifPresent(existing -> {
                    existing.deactivate();
                    repository.save(existing);
                    log.info("Deactivated previous prompt version {} [name={}, docType={}]",
                            existing.getId(), name, docType);
                });

        PromptVersion version = new PromptVersion(name, promptType, content, contentHash, docType);
        repository.save(version);

        log.info("Created prompt version {} [name={}, hash={}, docType={}]",
                version.getId(), name, contentHash, docType);
        return version.toDto();
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<PromptVersionDto> findById(UUID id) {
        return repository.findById(id).map(PromptVersion::toDto);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<PromptVersionDto> findActiveByNameAndDocType(String name, String docType) {
        return repository.findByNameAndDocTypeAndActiveTrue(name, docType)
                .map(PromptVersion::toDto);
    }

    @Override
    @Transactional(readOnly = true)
    public List<PromptVersionDto> findByDocType(String docType) {
        return repository.findByDocType(docType)
                .stream()
                .map(PromptVersion::toDto)
                .toList();
    }

    private static String sha256(String content) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hash = digest.digest(content.getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(hash);
        } catch (NoSuchAlgorithmException e) {
            // SHA-256 is mandatory in every JDK — this cannot happen.
            throw new IllegalStateException("SHA-256 not available", e);
        }
    }
}
