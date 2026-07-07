/**
 * Organization module — the tenancy root (design 3.2).
 *
 * <p>Two org types exist: {@code MERCHANT_BANKER_FIRM} and {@code ISSUER_COMPANY}. No data is
 * ever visible across organizations except through an <b>engagement</b> (an MB firm ↔ issuer
 * link scoped to one filing). The engagement is the single sharing primitive; there is no query
 * path that joins issuer data to an MB org except through it.
 */
@org.springframework.modulith.ApplicationModule(displayName = "Organization")
package com.platform.organization;
