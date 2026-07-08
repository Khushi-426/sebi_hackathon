/**
 * Merchant Banker module — MB firm registry and mandate management (§3.5).
 *
 * <p>Holds each MB firm's SEBI registration number and validity window, and the mandates
 * (firm ↔ issuer ↔ filing role) that authorize work. A lapsed SEBI registration blocks new filing
 * creation and warns on active ones. Form A / Form G orchestration lives here but delegates rendering
 * to the export module.
 */
@org.springframework.modulith.ApplicationModule(displayName = "Merchant Banker")
package com.platform.merchantbanker;
