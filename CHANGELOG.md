# Changelog

All notable changes to this project will be documented in this file.

## [Unreleased]

### Added
- **Phase 5: Capital-Structure Builder**: Exposed REST API endpoints (`CapitalStructureController`) for capital structure event recording and snapshot retrieval. Created unit/integration tests to guarantee correctness of the deterministic Java cap-table roll-forward engine (`CapTableRollForwardEngine`) against splits, bonuses, allotments, and buybacks.
- **Phase 4: Rule Engine & Eligibility Validator**: Expanded `JsonLogicEvaluator` with the `in` operator. Seeded the "2025-amended ICDR SME Pilot Set" comprising track record, capital, and debarment rules. Created dedicated test suite for evaluation logic.
- **Phase 3: Live Registry Adapters**: Replaced hardcoded registry stubs with real `RestClient`-based adapters for MCA21, SEBI, GSTN, and ECourts. Configured external URLs via `application.yml`.
- **Phase 2: Document Vault**: Added MinIO integration and `POST /api/v1/documents` endpoint for uploading and storing documents. Includes S3 compatible client and multipart upload support.
- **Phase 1: OpenAPI/Swagger**: Added `springdoc-openapi-starter-webmvc-ui` for Swagger documentation available at `/swagger-ui.html`. Annotated controllers with `@Operation` and `@Schema`.

### Phase 6: Class A Generation
- Added GenerationController to expose deterministic template generation (Class A and Class B).
- Added UpdateReviewStatusRequest DTO.
- Added GenerationControllerIntegrationTest with MockMvc.


### Phase 3: Auth Rate Limiting
- Added LoginRateLimiter using a Redis-backed Lua script for token-bucket rate limiting (5 req/min).
- Updated AuthController to apply rate limits to /login keyed on IP + username.
- Added Mockito unit tests to verify limits and fail-closed behavior on Redis outage.
- Documented limits in HOW_TO_RUN.md.


### Phase 4: Audit Chain Viewer
- Added AuditController to expose the tamper-evident hash chain.
- Implemented GET /api/v1/audit to view logs filtered by organization.
- Implemented GET /api/v1/audit/verify to perform an on-demand cryptographic integrity check of the entire chain.


### Phase 5: Extraction Pipeline Stub
- Created AiJobController to expose the integration contract for the simulated Python AI worker.
- Added GET /api/v1/jobs/pending to allow the worker to pull DISPATCHED jobs.
- Added POST /api/v1/jobs/{id}/results to allow the worker to push extraction results back to the orchestrator.

