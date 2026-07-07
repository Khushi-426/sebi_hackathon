/**
 * AI Integration module — the only code path that dispatches AI work (design 3.22, 11).
 *
 * <p>Manages job contracts, prompt/schema version registry, model routing, cost metering,
 * response validation, and caching. No other module may import an LLM SDK or call Gemini
 * directly — this boundary is ArchUnit-enforced.
 */
@org.springframework.modulith.ApplicationModule(displayName = "AI Integration")
package com.platform.aiintegration;
