package com.platform.audit.api;

/**
 * The only way to write the audit log. Every module depends on this interface (design 3.20).
 *
 * <p>Implementations record within the <b>caller's</b> transaction: if the surrounding business
 * transaction rolls back, so does the audit row, and vice-versa. Auditability is a correctness
 * requirement, not best-effort logging.
 */
public interface AuditService {

    /**
     * Append one entry to the hash chain, attributing it to the current {@code TenantContext}
     * principal. Must be called inside an active transaction.
     */
    void record(AuditEntry entry);

    /**
     * Verify the entire chain and report the first tampered row (admin/compliance use).
     * O(n) walk — intended for scheduled integrity checks and Form-A evidence, not hot paths.
     */
    ChainVerification verifyChain();

    /**
     * @param intact       true if every row's stored hash matches its recomputed hash
     * @param rowsChecked  number of rows walked
     * @param firstBrokenSeq sequence number of the first tampered row, or -1 if intact
     */
    record ChainVerification(boolean intact, long rowsChecked, long firstBrokenSeq) {
    }

    /**
     * Fetch the audit logs for a given organization (descending order).
     */
    java.util.List<AuditLogDto> getLogsByOrganization(java.util.UUID organizationId);
}
