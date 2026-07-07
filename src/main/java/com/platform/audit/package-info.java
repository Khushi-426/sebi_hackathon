/**
 * Audit module — the append-only, hash-chained record of every state change and every read of
 * a sensitive field (design 3.20).
 *
 * <p>This is a product feature, not ops hygiene: the evidence binder and the Form A working
 * papers both consume it. Writes are coupled to the business transaction that caused them, so
 * an audit-write failure rolls the business change back — there is no such thing as an
 * unaudited state change (guardrail invariant, design 15).
 */
@org.springframework.modulith.ApplicationModule(displayName = "Audit")
package com.platform.audit;
