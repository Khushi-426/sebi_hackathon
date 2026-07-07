package com.platform.user.api;

/**
 * The atomic capabilities checked by Spring Security method security and the central policy
 * evaluator (design 13, RBAC + ABAC). Static, enum-backed rows: adding a capability is a
 * reviewed code change. Coarse RBAC lives here; fine ABAC conditions (engagement membership,
 * credential, section class, fact sensitivity) are evaluated on workflow transitions.
 */
public enum Permission {
    MANAGE_ORG_USERS,
    CREATE_FILING,
    TRANSITION_FILING,
    UPLOAD_DOCUMENT,
    VIEW_DOCUMENT,
    CONFIRM_FACT,
    /** Restricted to CA/CS-credentialed users; marks facts PROFESSIONAL_CERTIFIED. */
    CERTIFY_FACT,
    RUN_RULES,
    VIEW_CAP_TABLE,
    DRAFT_SECTION,
    REVIEW_SECTION,
    APPROVE_SECTION,
    EXPORT_FILING,
    /** Compliance admin: author/publish rule-set versions. */
    PUBLISH_RULESET,
    VIEW_SENSITIVE_FIELD,
    /** Loudly-audited administrative intervention (workflow surgery, etc.). */
    ADMIN_OVERRIDE
}
