/**
 * Analytics module — read-only projections over other modules' public data (§3.21).
 *
 * <p>Owns no source-of-truth data. Derives the filing readiness score (a weighted rollup of rule
 * pass-rate, consistency resolution-rate, and review completion-rate), plus productivity and quality
 * signals. Everything here is a read model assembled through other modules' {@code api} services —
 * trivially extractable to a read replica and a separate service later.
 */
@org.springframework.modulith.ApplicationModule(displayName = "Analytics")
package com.platform.analytics;
