package com.platform.user.api;

import java.util.Set;

import static com.platform.user.api.Permission.*;

/**
 * Role templates per organization type (design 4.2). Each role resolves to a fixed permission
 * set. Roles are modelled here as an enum for the spine; the design's "roles are data" posture
 * is preserved by keeping the role→permission mapping in one place that can migrate to a
 * {@code role}/{@code permission} table without changing callers, which depend only on
 * {@link #permissions()}.
 */
public enum RoleType {

    MB_PARTNER(Set.of(
            MANAGE_ORG_USERS, CREATE_FILING, TRANSITION_FILING, VIEW_DOCUMENT, RUN_RULES,
            VIEW_CAP_TABLE, REVIEW_SECTION, APPROVE_SECTION, EXPORT_FILING, VIEW_SENSITIVE_FIELD)),

    MB_ANALYST(Set.of(
            VIEW_DOCUMENT, UPLOAD_DOCUMENT, CONFIRM_FACT, RUN_RULES, VIEW_CAP_TABLE,
            DRAFT_SECTION, REVIEW_SECTION)),

    ISSUER_ADMIN(Set.of(
            MANAGE_ORG_USERS, UPLOAD_DOCUMENT, VIEW_DOCUMENT, CONFIRM_FACT, VIEW_CAP_TABLE)),

    /** Chartered Accountant — the only role that may certify restated-financial facts. */
    CA(Set.of(VIEW_DOCUMENT, CONFIRM_FACT, CERTIFY_FACT, VIEW_CAP_TABLE, REVIEW_SECTION)),

    /** Company Secretary — confirms capital-structure and corporate-approval facts. */
    CS(Set.of(VIEW_DOCUMENT, CONFIRM_FACT, CERTIFY_FACT, VIEW_CAP_TABLE, REVIEW_SECTION)),

    LEGAL(Set.of(VIEW_DOCUMENT, CONFIRM_FACT, REVIEW_SECTION)),

    PLATFORM_COMPLIANCE_ADMIN(Set.of(PUBLISH_RULESET, ADMIN_OVERRIDE, VIEW_SENSITIVE_FIELD));

    private final Set<Permission> permissions;

    RoleType(Set<Permission> permissions) {
        this.permissions = permissions;
    }

    public Set<Permission> permissions() {
        return permissions;
    }
}
