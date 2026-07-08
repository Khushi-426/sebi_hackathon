# DRHP Automation Platform

India SME IPO preparation, validation & evidence platform. Implements the approved
**Engineering Design Document v2** (`../drhp-platform-design-v2.md`).

> **Thesis:** the platform does not *write* a DRHP. It extracts facts from source documents and
> registries, cross-validates them against each other and against SEBI ICDR rules, and assembles a
> draft where every number traces to evidence. **Evidence becomes truth, not documents.**

## Architecture

A **Spring Boot 3 / Java 21 modular monolith** (Spring Modulith + ArchUnit enforce the module
boundaries at build time) plus a future fleet of stateless Python AI workers reachable only over a
RabbitMQ job contract. All business logic is in Java (guardrail **G6**); LLMs compute nothing
(**G2**).

Each module has three packages:

| package | visibility | contents |
|---|---|---|
| `api` | named interface — importable by other modules | public interfaces + DTOs |
| `events` | named interface | domain events the module publishes |
| `internal` | sealed — build fails on cross-module import | services, repositories, JPA entities |

## What is implemented (build sequence step 1 — the spine)

The deterministic foundation everything else hangs on. No LLM dependence.

| Module | Highlights |
|---|---|
| `shared` | UUIDv7 ids, `Money` (canonical INR, guardrail G2), `BaseEntity`/`TenantScopedEntity`, domain-event envelope, `TenantContext`, `AuditHashChain` |
| `audit` | Append-only, **hash-chained** `audit_log` (tamper-evident); writes coupled to the caller's transaction; sensitive reads logged; INSERT-only DB posture |
| `organization` | Tenancy root (MB firm / issuer); **engagement** as the only cross-tenant bridge, with scoped grants |
| `document` | Document vault + MinIO upload + extraction orchestration |
| `user` | Profiles with professional identity (CA/CS/DIN); role templates → permission sets; filing-scoped roles |
| `auth` | Argon2id credentials; opaque **revocable** Redis sessions (fail-closed on outage); RFC 6238 TOTP MFA (mandatory for MB/admin roles); `CurrentPrincipal` resolver; Spring Security + bearer filter |

**Data model:** Flyway `V1__baseline_spine.sql` — identity, tenancy, RBAC, engagements, auth,
consent, and the hash-chained audit log, with Row-Level-Security policies scaffolded (see the
migration header for the production enablement steps).

**Tests (all DB-free, run without Docker):** UUIDv7 monotonicity, `Money` arithmetic/normalization,
audit hash-chain determinism + tamper detection, TOTP against the RFC 6238 vector, the **ArchUnit**
module-boundary rules, and the **Spring Modulith** `verify()`. 19 tests, green.

## Build & test

Uses the bundled Maven wrapper (no system Maven needed). Requires a JDK 21+ (`JAVA_HOME` set).

```bash
./mvnw test          # compile + run the DB-free unit/architecture tests
./mvnw -DskipTests package
```

On Windows PowerShell:

```powershell
$env:JAVA_HOME = "C:\Program Files\Java\jdk-23"
.\mvnw.cmd test
```

## Run locally

The application needs Postgres (pgvector), Redis, and RabbitMQ. Bring them up with Docker:

```bash
docker compose up -d          # postgres:5432, redis:6379, rabbitmq:5672 (+15672 UI)
./mvnw spring-boot:run        # starts the API on :8080, Flyway applies V1
```

Health check: `GET http://localhost:8080/actuator/health`.
Login endpoint (once users are seeded): `POST /api/v1/auth/login`.

Config is environment-overridable (`DB_URL`, `REDIS_HOST`, `RABBITMQ_HOST`, …); see
`src/main/resources/application.yml`. Use the `dev` profile for verbose logging and
baseline-on-migrate.

## Guardrails wired into the spine

- **G1/G2** — `Money` keeps every rupee figure a typed, absolute-INR value; no arithmetic in an LLM path.
- **G4/G5** — permission model and (coming) workflow state machine make human authority non-bypassable.
- **G6** — module boundaries are compiler-enforced; `ArchUnit` fails the build on any cross-module `internal` import.
- **Auditability is a correctness requirement** — audit writes share the business transaction; the chain is tamper-evident.
- **Fail closed** — session store outage → 503, never an unverified session treated as valid.

## Next in the build sequence (design §19)

> **UPDATE (July 2026)**: The platform has progressed significantly. We have successfully implemented:
> - **Phase 3:** Redis-backed rate limiting for authentication.
> - **Phase 4:** Exposed the tamper-evident hash chain viewer and cryptographic integrity check endpoints.
> - **Phase 5:** Built the AI worker integration REST contract (polling pending extraction jobs and pushing facts).
> - **Frontend:** Scaffolded the modern Next.js Merchant Banker Portal in `drhp-frontend`.

2. Data model + document vault + extraction for the 4 highest-value doc types + golden datasets
3. MCA21 (licensed provider) + RBI/SEBI list adapters
4. Rule engine + eligibility validator (2025-amended ICDR set) + rule test suite
5. Capital-structure builder
6. Class A generation (zero-hallucination demo milestone)

> The standing rule from the design carries forward: **do not let a flashy Class C demo pull the
> sequencing forward.** Evidence and rules first, generation last.
```
