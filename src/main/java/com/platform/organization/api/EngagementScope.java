package com.platform.organization.api;

/**
 * The discrete capabilities an engagement can grant an MB firm over an issuer's filing data.
 * Kept a closed enum so a grant is auditable and a typo can never widen access.
 */
public enum EngagementScope {
    VIEW_DOCUMENTS,
    UPLOAD_DOCUMENTS,
    VIEW_FACTS,
    RUN_RULES,
    VIEW_CAP_TABLE,
    DRAFT_SECTIONS,
    REVIEW_SECTIONS,
    EXPORT_FILING
}
