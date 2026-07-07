package com.platform.audit.api;

/**
 * The audited verb. Deliberately a closed enum: what the platform considers an auditable event
 * is a compliance decision, so adding one is a reviewed code change, not free-form text.
 */
public enum AuditAction {
    CREATE,
    UPDATE,
    DELETE,
    /** A read of a sensitive-class field (PAN/KYC, litigation) — logged, not just writes. */
    READ_SENSITIVE,
    STATE_TRANSITION,
    LOGIN_SUCCEEDED,
    LOGIN_FAILED,
    SESSION_REVOKED,
    PERMISSION_DENIED,
    EXPORT,
    /** An explicit, loudly-audited administrative intervention (e.g. workflow surgery). */
    ADMIN_OVERRIDE
}
