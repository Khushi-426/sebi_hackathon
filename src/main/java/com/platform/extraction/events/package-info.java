/**
 * Domain events published by the extraction module. These are part of the module's public
 * surface — other modules (fact persistence, workflow, notifications) subscribe to them via
 * Spring Modulith's {@code @ApplicationModuleListener}.
 */
@org.springframework.modulith.NamedInterface("events")
package com.platform.extraction.events;
