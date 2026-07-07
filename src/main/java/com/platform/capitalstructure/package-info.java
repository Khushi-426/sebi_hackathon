/**
 * Capital Structure module — deterministic cap-table roll-forward and corporate action calculations (§3.13).
 *
 * <p>Replays chronological PAS-3 and MGT-7 allotment/transfer/split events to compute running share count,
 * paid-up capital, promoter holding percentages, and lock-in schedules. Emits events when cap table changes
 * or when gaps in allotment history are detected.
 */
@org.springframework.modulith.ApplicationModule(displayName = "Capital Structure")
package com.platform.capitalstructure;
