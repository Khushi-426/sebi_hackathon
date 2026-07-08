/**
 * Notification module — in-app and email delivery of workflow-relevant events (§3.18).
 *
 * <p>Template-based only: no free-form LLM email content ever. Subscribes broadly (SLA breaches,
 * workflow transitions, consent expiry, exception resolution), respects per-user digest preferences,
 * and records every delivery attempt. Notifications are never the sole record of anything — the queue
 * views remain the source of truth; a failed email is a retry, not a lost fact.
 */
@org.springframework.modulith.ApplicationModule(displayName = "Notification")
package com.platform.notification;
