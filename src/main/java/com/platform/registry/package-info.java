/**
 * Registry module — data-rail adapters for MCA21, GSTN, eCourts, and RBI/SEBI debarred lists (§3.10).
 *
 * <p>Handles consent-gated pulling, immutable snapshot versioning, JSON diffing against prior
 * snapshots, and adapter health/schema-drift monitoring. Emits events for evidence layer fact
 * creation and consistency checks.
 */
@org.springframework.modulith.ApplicationModule(displayName = "Registry")
package com.platform.registry;
