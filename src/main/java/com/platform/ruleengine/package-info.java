/**
 * Rule Engine module — deterministic evaluation of SEBI ICDR regulations and Schedule VI checklists (§3.11, §7).
 *
 * <p>Uses a versioned rule catalog with constrained JSON logic DSL. Every evaluation creates an
 * immutable {@code rule_evaluation} record with an input snapshot so results are 100% bit-for-bit
 * reproducible for audit defense.
 */
@org.springframework.modulith.ApplicationModule(displayName = "Rule Engine")
package com.platform.ruleengine;
