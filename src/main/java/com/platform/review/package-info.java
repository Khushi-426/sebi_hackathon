/**
 * Review module — Merchant Banker portal backend and due diligence review engine (§3.17, §10).
 *
 * <p>Aggregates blocking and warning signals into a unified exception queue, orchestrates section
 * review state transitions with strict role guards (CA Auditor, Legal Counsel, Merchant Banker),
 * manages threaded annotations, and auto-invalidates approvals when underlying facts become stale.
 */
@org.springframework.modulith.ApplicationModule(displayName = "Review")
package com.platform.review;
