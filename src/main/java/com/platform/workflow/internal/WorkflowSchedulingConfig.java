package com.platform.workflow.internal;

import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.EnableScheduling;

/** Enables the SLA sweep timer (§10.2). */
@Configuration
@EnableScheduling
class WorkflowSchedulingConfig {
}
