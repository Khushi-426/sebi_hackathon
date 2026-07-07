/**
 * Extraction module — Java-side orchestration of the Python extraction pipeline (design 3.8, 8).
 *
 * <p>Selects the appropriate schema by doc_type, dispatches extraction jobs to RabbitMQ,
 * validates returned results against the field schema, gates by confidence thresholds, routes
 * low-confidence fields to the human confirmation queue, and captures correction feedback.
 * The module never calls an LLM directly — it delegates to {@code aiintegration}.
 */
@org.springframework.modulith.ApplicationModule(displayName = "Extraction")
package com.platform.extraction;
