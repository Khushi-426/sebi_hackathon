/**
 * Document module — the vault for every source artifact uploaded or pulled into the platform
 * (design 3.7).
 *
 * <p>Handles upload (multipart to S3 via pre-signed URLs), SHA-256 deduplication per filing,
 * classification orchestration, document lifecycle management, and malware scanning coordination.
 * A document never enters the extraction pipeline without passing through this module's gates.
 */
@org.springframework.modulith.ApplicationModule(displayName = "Document")
package com.platform.document;
