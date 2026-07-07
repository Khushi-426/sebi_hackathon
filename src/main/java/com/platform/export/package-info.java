/**
 * Export module — final assembly of regulatory filings and due diligence certificates (§3.19).
 *
 * <p>Orchestrates Form A due diligence certificates, Form G eligibility reports, DRHP Prospectus
 * bundles, and evidence binder appendices. Enforces a non-bypassable gate: export refuses with an
 * itemized blocker list if any section is unapproved or any blocking exception remains open.
 */
@org.springframework.modulith.ApplicationModule(displayName = "Export")
package com.platform.export;
