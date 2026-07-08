package com.platform.audit.internal;

import com.platform.audit.api.AuditEntry;
import com.platform.audit.api.AuditService;
import com.platform.shared.audit.AuditHashChain;
import com.platform.shared.tenant.TenantContext;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;
import java.util.Objects;
import java.util.UUID;

@Service
class AuditServiceImpl implements AuditService {

    /** Arbitrary but fixed key for the transaction-scoped advisory lock that serializes the chain. */
    private static final long CHAIN_LOCK_KEY = 0x4452_4850_4155_4454L; // "DRHPAUDT"
    private static final char FIELD_SEP = (char) 0x1e; // ASCII record separator

    private final AuditLogRepository repository;

    @PersistenceContext
    private EntityManager entityManager;

    AuditServiceImpl(AuditLogRepository repository) {
        this.repository = repository;
    }

    @Override
    @Transactional(propagation = Propagation.REQUIRED)
    public void record(AuditEntry entry) {
        Objects.requireNonNull(entry, "entry");
        TenantContext.Context ctx = TenantContext.require();

        // Serialize chain appends for this transaction. The lock releases at commit/rollback, so
        // the row we read as "head" cannot be superseded by a concurrent writer mid-append.
        acquireChainLock();

        String prevHash = repository.findTopByOrderBySeqDesc()
                .map(AuditLog::getRowHash)
                .orElse(AuditHashChain.GENESIS);

        Instant occurredAt = Instant.now();
        String canonicalPayload = canonicalize(
                occurredAt, entry, ctx.principalType().name(), ctx.principalId(), ctx.organizationId());
        String rowHash = AuditHashChain.computeRowHash(prevHash, canonicalPayload);

        AuditLog row = AuditLog.builder()
                .occurredAt(occurredAt)
                .action(entry.action())
                .actorType(ctx.principalType().name())
                .actorId(ctx.principalId())
                .organizationId(ctx.organizationId())
                .entityType(entry.entityType())
                .entityId(entry.entityId())
                .beforeDigest(entry.beforeDigest())
                .afterDigest(entry.afterDigest())
                .sensitiveClass(entry.sensitiveClass())
                .reason(entry.reason())
                .prevRowHash(prevHash)
                .rowHash(rowHash)
                .build();

        repository.save(row);
    }

    @Override
    @Transactional(readOnly = true)
    public ChainVerification verifyChain() {
        List<AuditLog> rows = repository.findAllByOrderBySeqAsc();
        String expectedPrev = AuditHashChain.GENESIS;
        long checked = 0;
        for (AuditLog row : rows) {
            checked++;
            if (!expectedPrev.equals(row.getPrevRowHash())) {
                return new ChainVerification(false, checked, row.getSeq());
            }
            String payload = canonicalize(
                    row.getOccurredAt(), toEntry(row), row.getActorType(), row.getActorId(), row.getOrganizationId());
            String recomputed = AuditHashChain.computeRowHash(row.getPrevRowHash(), payload);
            if (!recomputed.equals(row.getRowHash())) {
                return new ChainVerification(false, checked, row.getSeq());
            }
            expectedPrev = row.getRowHash();
        }
        return new ChainVerification(true, checked, -1L);
    }

    @Override
    @Transactional(readOnly = true)
    public List<com.platform.audit.api.AuditLogDto> getLogsByOrganization(UUID organizationId) {
        return repository.findByOrganizationIdOrderBySeqDesc(organizationId).stream()
                .map(row -> new com.platform.audit.api.AuditLogDto(
                        row.getId(), row.getSeq(), row.getOccurredAt(), row.getAction(),
                        row.getActorType(), row.getActorId(), row.getOrganizationId(),
                        row.getEntityType(), row.getEntityId(), row.getReason(), row.getRowHash()
                )).toList();
    }

    private void acquireChainLock() {
        entityManager.createNativeQuery("select pg_advisory_xact_lock(:key)")
                .setParameter("key", CHAIN_LOCK_KEY)
                .getSingleResult();
    }

    /**
     * Deterministic serialization of the audited fields. Field order and separator are fixed so
     * {@link #verifyChain()} recomputes byte-for-byte what {@link #record} committed. Nulls become
     * empty strings; {@link Instant} is rendered as its ISO-8601 form.
     */
    private static String canonicalize(
            Instant occurredAt, AuditEntry entry, String actorType, UUID actorId, UUID organizationId) {
        StringBuilder sb = new StringBuilder(256);
        append(sb, occurredAt.toString());
        append(sb, entry.action().name());
        append(sb, actorType);
        append(sb, str(actorId));
        append(sb, str(organizationId));
        append(sb, entry.entityType());
        append(sb, str(entry.entityId()));
        append(sb, entry.beforeDigest());
        append(sb, entry.afterDigest());
        append(sb, entry.sensitiveClass());
        append(sb, entry.reason());
        return sb.toString();
    }

    private static void append(StringBuilder sb, String value) {
        sb.append(value == null ? "" : value).append(FIELD_SEP);
    }

    private static String str(UUID v) {
        return v == null ? "" : v.toString();
    }

    private static AuditEntry toEntry(AuditLog row) {
        return new AuditEntry(
                row.getAction(), row.getEntityType(), row.getEntityId(),
                row.getBeforeDigest(), row.getAfterDigest(), row.getSensitiveClass(), row.getReason());
    }
}
