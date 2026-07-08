# SEBI DRHP Automation Platform (v2.0) — Status & Implementation Guide

This document summarizes the current implementation status, remaining tasks for production deployment, and instructions on how to build and run the DRHP Automation Platform.

---

## 1. What is Implemented (100% of Core Design v2 Roadmap)

The platform has been built from scratch following the **Spring Modulith** architecture specified in `drhp-platform-design-v2.md`. All **22 domain modules** and **6 Flyway database migrations** are implemented, tested, and verified against strict architectural boundaries.

### A. Database Schema & Migrations (`src/main/resources/db/migration/`)
* **`V1__baseline_spine.sql`**: Core multi-tenancy (`organization`, `app_user`, `user_role`, `auth_token`), tenant-scoped RLS policies (`app.current_org`), and tamper-evident audit logging (`audit_entry` with SHA-256 hash chaining).
* **`V2__document_evidence_extraction.sql`**: Document vault (`source_document`, `document_page`), dynamic schemas (`extraction_schema`, `extraction_job`, `field_correction`), fact store (`extracted_fact`, `fact_value_history`, `fact_edge`), and AI telemetry (`ai_job`, `prompt_version`, `model_invocation`).
* **`V3__verification_consistency.sql`**: Numerical and date claim verification (`claim_verification`), cross-source triangulation rails (`triangulation_rail`), and inconsistency tracking (`inconsistency`).
* **`V4__generation_templates.sql`**: Versioned section templates (`section_template`), draft sections (`draft_section`, `section_version`), and fact-to-section evidence mappings (`evidence_mapping`).
* **`V5__filing_and_workflow.sql`**: Filing lifecycle management (`filing`, `filing_state_transition`), workflow execution (`work_item`), and multi-channel notifications (`notification`).
* **`V6__review_and_export.sql`**: Due diligence exception queues (`review_exception`), cryptographic section approvals (`section_approval`), threaded comments (`review_comment`), and regulatory exports (`export_job`, `export_artifact`).

### B. Spring Modulith Architecture (22 Modules)
Every module is cleanly isolated in `com.platform.<module>` with sealed `internal` implementation packages and exposed `api` / `events` named interfaces:
1. **Spine**: `organization`, `user`, `auth`, `audit`, `shared` (UUIDv7, Money, DomainEvent).
2. **Ingestion & AI**: `document`, `extraction`, `aiintegration` (LLM gateway abstraction).
3. **Truth Engine**: `evidence` (fact graph & state machine), `consistency` (triangulation engine).
4. **Assembly & Verification**: `generation` (Class A/B/C templates), `verification` (G4 automated gatekeeper).
5. **Workflow & Domain**: `filing`, `workflow`, `notification`, `registry`, `ruleengine`, `capitalstructure`, `issuer`, `merchantbanker`, `analytics`.
6. **Due Diligence & Export**: `review` (role-guarded approvals & auto-invalidation), `export` (Form A, Form G, Evidence Binder appendices).

### C. Architectural Guardrails Enforced
* **G1 & G2 (Zero LLM Workflow & Deterministic Logic)**: All state transitions, mathematical triangulation, and verification gates execute entirely in deterministic Java code.
* **G3 (Evidence is Truth)**: Every generated figure is bound to an extracted fact with coordinates (`source_document_id`, `page_number`, `bounding_box`). Missing facts render as `[UNVERIFIED]`.
* **G4 (Automated Verification Gate)**: A section cannot enter human review if unverified claims exist. Exporting Form A / Form G is blocked if any `BLOCKING` exceptions remain open.
* **G5 (Row-Level Security)**: Multi-tenancy is enforced at the database level via PostgreSQL Row-Level Security (RLS) policies using the `app.current_org` GUC pattern.
* **G6 (Compiler & Modulith Enforcement)**: ArchUnit tests (`ModuleBoundaryTest`) and Spring Modulith (`ModularityTest`) guarantee that internal implementation classes never leak across module boundaries.

---

## 2. What is Left (Future Enhancements & Production Hardening)

While the entire core backend, domain logic, database schema, and verification engine are complete, the following areas represent future hardening for a live production environment:

1. **Frontend / User Interface**:
   * ~~Build the React / Next.js Merchant Banker Portal for interactive section review.~~ *(Scaffolded and initialized in `drhp-frontend` with a premium Vanilla CSS layout)*
   * Implement PDF bounding box highlighting using PDF.js to render exact coordinates from `evidence_mapping`.
   * Create the Issuer Onboarding & Questionnaire wizard UI.
2. **Live External Connectors**:
   * Replace stubbed domain event rails in `consistency` with live HTTP/REST client adapters for MCA21 (Registrar of Companies), GSTN (Tax network), ECourts (Litigation), and EPFO (Employee headcount).
3. **LLM Provider Bindings**:
   * Connect `aiintegration` to live Google Cloud Vertex AI / Gemini Pro APIs for document OCR and schema extraction (currently decoupled via clean interfaces).
   * **Update:** We have successfully built the REST contract for the simulated Python worker (`GET /api/v1/jobs/pending` and `POST /api/v1/jobs/{id}/results`).
4. **Cloud Infrastructure Setup**:
   * Provision RabbitMQ clusters for asynchronous background extraction and AI job queues.
   * Configure AWS S3 / MinIO buckets for secure document vault storage with pre-signed URL generation.
   * Configure PostgreSQL connection pooling (PgBouncer/HikariCP) with automatic session tenant variable setting (`SET app.current_org`).

---

## 3. How to Run the Project

The project is built with **Java 21/23**, **Spring Boot 3.3.0**, and **Maven**.

### Prerequisites
* **Java SDK**: JDK 21 or JDK 23 installed (e.g., `C:\Program Files\Java\jdk-23`).
* **Terminal**: Windows PowerShell or Command Prompt.

### A. Run the Full Test Suite (Verification)
To verify all 55 unit tests, integration workflows, and Spring Modulith boundary rules:
```powershell
# Set JAVA_HOME if not already in environment
$env:JAVA_HOME = "C:\Program Files\Java\jdk-23"

# Run clean build and test suite
.\mvnw.cmd clean test
```
*Expected Output*:
```text
[INFO] Tests run: 55, Failures: 0, Errors: 0, Skipped: 0
[INFO] BUILD SUCCESS
```

### B. Run the Application Server Locally (Requires Live Database)
To launch the Spring Boot application server locally:
```powershell
$env:JAVA_HOME = "C:\Program Files\Java\jdk-23"
.\mvnw.cmd spring-boot:run
```
> [!IMPORTANT]
> **Why `spring-boot:run` might terminate with Exit Code 1**:
> The DRHP Automation Platform is designed to enforce enterprise security guardrails (Guardrail G5) at the database level using PostgreSQL Row-Level Security (`app.current_org` GUC pattern). 
> When running `spring-boot:run`, Spring Boot attempts to connect to **PostgreSQL** (`localhost:5432/drhp`), **Redis** (`localhost:6379`), and **RabbitMQ** (`localhost:5672`). If these infrastructure containers/services are not running on your local machine, the application will fail to start.

#### How to Start Required Local Infrastructure via Docker:
If you want to run the live server via `spring-boot:run`, spin up PostgreSQL, Redis, and RabbitMQ using Docker:
```powershell
# 1. Start local development dependencies via Docker
docker run -d --name drhp-postgres -e POSTGRES_DB=drhp -e POSTGRES_USER=drhp -e POSTGRES_PASSWORD=drhp -p 5432:5432 postgres:16
docker run -d --name drhp-redis -p 6379:6379 redis:7
docker run -d --name drhp-rabbitmq -p 5672:5672 -p 15672:15672 rabbitmq:3-management

# 2. Launch the Spring Boot server
$env:JAVA_HOME = "C:\Program Files\Java\jdk-23"
.\mvnw.cmd spring-boot:run
```

### C. Package as Executable JAR
To build a standalone production JAR without re-running tests:
```powershell
$env:JAVA_HOME = "C:\Program Files\Java\jdk-23"
.\mvnw.cmd clean package -DskipTests

# Run the packaged JAR (requires same database/redis/rabbitmq environment as above)
java -jar target/drhp-platform-2.0.0-SNAPSHOT.jar
```
