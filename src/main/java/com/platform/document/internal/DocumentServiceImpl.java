package com.platform.document.internal;

import com.platform.audit.api.AuditEntry;
import com.platform.audit.api.AuditService;
import com.platform.document.api.DocumentService;
import com.platform.document.api.SourceDocumentDto;
import com.platform.document.events.DocumentClassified;
import com.platform.document.events.DocumentQuarantined;
import com.platform.document.events.DocumentUploaded;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Default implementation of {@link DocumentService}. Package-private: only the Spring
 * container instantiates it; external modules depend on the public interface.
 *
 * <p>Every mutating method is transactional so that the audit row, entity mutation, and
 * published event all share the same commit boundary. Events are dispatched via
 * {@link ApplicationEventPublisher}; Spring Modulith's transactional event listener
 * ensures they are delivered after commit for in-process consumers, and the transactional
 * outbox relays them to RabbitMQ for async consumers.
 */
@Service
class DocumentServiceImpl implements DocumentService {

    private static final String ENTITY_TYPE = "source_document";

    private final SourceDocumentRepository repository;
    private final AuditService auditService;
    private final ApplicationEventPublisher events;

    DocumentServiceImpl(
            SourceDocumentRepository repository,
            AuditService auditService,
            ApplicationEventPublisher events) {
        this.repository = repository;
        this.auditService = auditService;
        this.events = events;
    }

    @Override
    @Transactional
    public SourceDocumentDto upload(UUID organizationId, UUID filingId, String originalFilename,
                                    String s3Key, String sha256, String sourceChannel) {
        if (isDuplicate(filingId, sha256)) {
            throw new IllegalArgumentException(
                    "Duplicate document: a document with SHA-256 " + sha256
                            + " already exists for filing " + filingId);
        }

        SourceDocument doc = new SourceDocument(organizationId, filingId, originalFilename,
                s3Key, sha256, sourceChannel);
        doc = repository.save(doc);

        auditService.record(AuditEntry.created(ENTITY_TYPE, doc.getId(), sha256));
        events.publishEvent(new DocumentUploaded(
                doc.getId(), organizationId, filingId, sha256, sourceChannel, originalFilename));

        return doc.toDto();
    }

    @Override
    @Transactional
    public void markScanned(UUID documentId) {
        SourceDocument doc = require(documentId);
        String previousStatus = doc.getStatus();
        doc.transitionToScanned();
        repository.save(doc);

        auditService.record(AuditEntry.transition(ENTITY_TYPE, documentId,
                previousStatus + " → SCANNED"));
    }

    @Override
    @Transactional
    public void classify(UUID documentId, String docType, double confidence) {
        SourceDocument doc = require(documentId);
        String previousStatus = doc.getStatus();
        doc.transitionToClassified(docType, confidence);
        repository.save(doc);

        auditService.record(AuditEntry.transition(ENTITY_TYPE, documentId,
                previousStatus + " → CLASSIFIED (docType=" + docType + ", confidence=" + confidence + ")"));
        events.publishEvent(new DocumentClassified(
                doc.getId(), doc.getOrganizationId(), doc.getFilingId(), docType, confidence));
    }

    @Override
    @Transactional
    public void markExtracting(UUID documentId) {
        SourceDocument doc = require(documentId);
        String previousStatus = doc.getStatus();
        doc.transitionToExtracting();
        repository.save(doc);

        auditService.record(AuditEntry.transition(ENTITY_TYPE, documentId,
                previousStatus + " → EXTRACTING"));
    }

    @Override
    @Transactional
    public void markExtracted(UUID documentId, int pageCount) {
        SourceDocument doc = require(documentId);
        String previousStatus = doc.getStatus();
        doc.transitionToExtracted(pageCount);
        repository.save(doc);

        auditService.record(AuditEntry.transition(ENTITY_TYPE, documentId,
                previousStatus + " → EXTRACTED (pageCount=" + pageCount + ")"));
    }

    @Override
    @Transactional
    public void markFailed(UUID documentId, String reason) {
        SourceDocument doc = require(documentId);
        String previousStatus = doc.getStatus();
        doc.transitionToFailed(reason);
        repository.save(doc);

        auditService.record(AuditEntry.transition(ENTITY_TYPE, documentId,
                previousStatus + " → FAILED: " + reason));
    }

    @Override
    @Transactional
    public void quarantine(UUID documentId, String reason) {
        SourceDocument doc = require(documentId);
        String previousStatus = doc.getStatus();
        doc.transitionToQuarantined(reason);
        repository.save(doc);

        auditService.record(AuditEntry.transition(ENTITY_TYPE, documentId,
                previousStatus + " → QUARANTINED: " + reason));
        events.publishEvent(new DocumentQuarantined(
                doc.getId(), doc.getOrganizationId(), doc.getFilingId(), reason));
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<SourceDocumentDto> findById(UUID documentId) {
        return repository.findById(documentId)
                .filter(doc -> !doc.isDeleted())
                .map(SourceDocument::toDto);
    }

    @Override
    @Transactional(readOnly = true)
    public List<SourceDocumentDto> findByFiling(UUID filingId) {
        return repository.findByFilingIdAndDeletedAtIsNull(filingId)
                .stream()
                .map(SourceDocument::toDto)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public boolean isDuplicate(UUID filingId, String sha256) {
        return repository.findByFilingIdAndSha256(filingId, sha256)
                .filter(doc -> !doc.isDeleted())
                .isPresent();
    }

    // ---- Helpers ----

    private SourceDocument require(UUID documentId) {
        return repository.findById(documentId)
                .filter(doc -> !doc.isDeleted())
                .orElseThrow(() -> new IllegalArgumentException(
                        "Unknown or deleted document: " + documentId));
    }
}
