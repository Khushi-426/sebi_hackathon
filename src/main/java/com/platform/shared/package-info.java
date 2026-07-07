/**
 * Shared kernel — the only module every other module may import.
 *
 * <p>Contains cross-cutting primitives with <b>no business logic</b>: identifiers, the money
 * value object, the domain-event envelope, tenant context, and the audit hash-chain utility.
 * By deliberate design this module has no dependency on any other platform module, so it can
 * never become a back channel that lets, say, the generation module reach document text.
 *
 * <p>Marked as an open Spring Modulith module: its types are part of every module's allowed
 * surface, so callers do not need to route through a named interface to use the kernel.
 */
@org.springframework.modulith.ApplicationModule(type = org.springframework.modulith.ApplicationModule.Type.OPEN)
package com.platform.shared;
