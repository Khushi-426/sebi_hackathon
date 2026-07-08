package com.platform.audit.internal;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

interface AuditLogRepository extends JpaRepository<AuditLog, UUID> {

    /** Head of the chain: the most recently appended row (by strict sequence). */
    Optional<AuditLog> findTopByOrderBySeqDesc();

    /** Full chain in append order, for integrity verification. */
    List<AuditLog> findAllByOrderBySeqAsc();

    /** Fetch audit logs for an organization. */
    List<AuditLog> findByOrganizationIdOrderBySeqDesc(UUID organizationId);
}
