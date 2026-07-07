/**
 * Public surface of the extraction module — the {@link com.platform.extraction.api.ExtractionService}
 * contract and its DTOs. This is the only package other modules may import; {@code internal} is
 * sealed by Spring Modulith and the ArchUnit boundary test.
 */
@org.springframework.modulith.NamedInterface("api")
package com.platform.extraction.api;
