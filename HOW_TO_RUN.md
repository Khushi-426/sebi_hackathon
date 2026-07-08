# How to Run the DRHP Automation Platform

A Spring Boot 3 / Java 21 modular monolith. This guide covers building, testing, and running the
platform locally, plus the REST surface exposed by each module.

> Architecture and rationale live in `../drhp-platform-design-v2.md` (Engineering Design Document v2).
> This file is only about **getting it running**.

---

## 1. Prerequisites

| Tool | Version | Notes |
|---|---|---|
| **JDK** | 21+ | 23 is what this repo is currently built/tested against. |
| **Docker** + Docker Compose | any recent | Only needed to *run* the app (Postgres + Redis + RabbitMQ). Not needed for the test suite. |
| **Maven** | — | Not required — use the bundled wrapper (`mvnw` / `mvnw.cmd`). |

You do **not** need a local Postgres/Redis/RabbitMQ install — `docker compose` provides them.

### ⚠️ JAVA_HOME on this machine
`JAVA_HOME` is currently set to `C:\Program Files\Java\jdk`, which does not exist — the real JDK is
`C:\Program Files\Java\jdk-23`. Fix it permanently (recommended) or set it per-shell:

- **PowerShell (permanent, current user):**
  ```powershell
  setx JAVA_HOME "C:\Program Files\Java\jdk-23"
  ```
  (open a new terminal afterwards)
- **PowerShell (this session only):**
  ```powershell
  $env:JAVA_HOME = "C:\Program Files\Java\jdk-23"
  ```
- **Git Bash (this session only):**
  ```bash
  export JAVA_HOME="/c/Program Files/Java/jdk-23"
  ```

---

## 2. Build & Test (no Docker required)

The test suite is **DB-free** — unit tests, the ArchUnit module-boundary checks, and the Spring
Modulith `verify()`. It runs without any infrastructure.

**PowerShell:**
```powershell
$env:JAVA_HOME = "C:\Program Files\Java\jdk-23"
.\mvnw.cmd test              # compile + run all tests (currently 55, green)
.\mvnw.cmd -DskipTests package   # build the runnable jar
```

**Git Bash:**
```bash
export JAVA_HOME="/c/Program Files/Java/jdk-23"
./mvnw test
./mvnw -DskipTests package
```

A green run ends with `BUILD SUCCESS` and `Tests run: 55, Failures: 0, Errors: 0`.

---

## 3. Run Locally

### 3.1 Start infrastructure
```bash
docker compose up -d
```
This starts:

| Service | Port | Purpose |
|---|---|---|
| Postgres (pgvector) | `5432` | system of record + vector search (db `drhp`, user/pass `drhp`/`drhp`) |
| Redis | `6379` | sessions, rate limits, idempotency keys |
| RabbitMQ | `5672` (AMQP), `15672` (management UI) | async work + inter-plane messaging |

Check they're healthy: `docker compose ps`. RabbitMQ UI: http://localhost:15672 (guest/guest).

### 3.2 Start the application
```bash
# PowerShell:  .\mvnw.cmd spring-boot:run
./mvnw spring-boot:run
```
On startup **Flyway applies migrations `V1`–`V8`** to an empty `drhp` database, and the seeders
populate the rule catalog, section templates, consistency definitions, the section-approval workflow
definition, and the baseline issuer questionnaire.

The API serves on **http://localhost:8080**.

### 3.3 Health check
```bash
curl http://localhost:8080/actuator/health      # -> {"status":"UP", ...}
```
Also exposed: `/actuator/info`, `/actuator/metrics`, `/actuator/prometheus`.

---

## 4. Configuration

Everything is environment-overridable (defaults in `src/main/resources/application.yml`):

| Env var | Default | Meaning |
|---|---|---|
| `DB_URL` | `jdbc:postgresql://localhost:5432/drhp` | Postgres JDBC URL |
| `DB_USERNAME` / `DB_PASSWORD` | `drhp` / `drhp` | DB credentials |
| `REDIS_HOST` / `REDIS_PORT` | `localhost` / `6379` | Redis |
| `RABBITMQ_HOST` / `RABBITMQ_PORT` | `localhost` / `5672` | RabbitMQ |
| `SERVER_PORT` | `8080` | HTTP port |
| `workflow.sla-sweep-interval-ms` | `60000` | how often the workflow SLA sweep runs |

**Profiles** (`spring.profiles.active`, default `api`):
- `api` — REST + business logic (what you run for local dev).
- `worker` — same codebase, queue consumers + scheduled jobs.
- `dev` — verbose logging + `baseline-on-migrate` (see `application-dev.yml`); activate with
  `--spring.profiles.active=api,dev`.

Schema is owned by Flyway (`ddl-auto: validate`) — Hibernate never mutates DDL.

---

## 5. REST Surface by Module

All under `http://localhost:8080`. Auth is via opaque bearer sessions
(`POST /api/v1/auth/login` → `Authorization: Bearer <token>`).

**API Documentation:** The interactive OpenAPI/Swagger UI is available at [http://localhost:8080/swagger-ui.html](http://localhost:8080/swagger-ui.html).

| Base path | Module | Key operations |
|---|---|---|
| `/api/v1/auth` | auth | `POST /login` (Rate limited: 5 req/min/IP+User), `POST /logout` |
| `/api/v1/issuers` | issuer | `POST /` create issuer (CIN-validated); `POST /{id}/parties`, `GET /{id}/parties` |
| `/api/v1/questionnaires` | issuer | `GET /{code}`; `POST /{code}/responses` (answers → facts); `GET /responses?filingId=` |
| `/api/v1/merchant-bankers` | merchantbanker | `POST /firms`; `POST /firms/{id}/mandates`; `GET /firms/{id}/mandates` |
| `/api/v1/filings` | filing | `POST /` (pins rule set); `POST /{id}/transition`; `GET /{id}`, `GET /{id}/history` |
| `/api/v1/documents` | document | `POST /` (multipart upload to MinIO vault) |
| `/api/v1/workflows` | workflow | `POST /instances`; `POST /instances/{id}/fire`; `GET /definitions/{name}` |
| `/api/v1/notifications` | notification | `GET /?recipientId=`; `GET /filing/{filingId}`; `POST /{id}/read`; `POST /preferences` |
| `/api/v1/analytics` | analytics | `GET /filings/{filingId}/readiness` |
| `/api/v1/audit` | audit | `GET /?organizationId={id}` (list entries); `GET /verify` (integrity check) |
| `/api/v1/jobs` | aiintegration | `GET /pending` (worker poll); `POST /{id}/results` (worker push) |

### Minimal end-to-end smoke walk
```bash
BASE=http://localhost:8080/api/v1

# 1. Register an issuer (org id must exist; seed one first in your data)
curl -s -X POST $BASE/issuers -H 'Content-Type: application/json' -d '{
  "organizationId":"<ORG_UUID>","cin":"U74999KA2015PTC082765",
  "legalName":"Acme SME Ltd","incorporationDate":"2015-06-01"}'

# 2. Open a filing (pins the rule set effective on startDate)
curl -s -X POST $BASE/filings -H 'Content-Type: application/json' -d '{
  "organizationId":"<ORG_UUID>","issuerId":"<ISSUER_UUID>",
  "merchantBankerFirmId":"<FIRM_UUID>","exchange":"NSE_EMERGE",
  "projectName":"Acme IPO","startDate":"2026-04-01"}'

# 3. Submit the issuer questionnaire — each answer becomes an evidence fact
curl -s -X POST $BASE/questionnaires/ISSUER_KYC/responses -H 'Content-Type: application/json' -d '{
  "organizationId":"<ORG_UUID>","filingId":"<FILING_UUID>","issuerId":"<ISSUER_UUID>",
  "answers":{"q_employee_count":"142","q_registered_office":"Pune, MH"}}'

# 4. Read the readiness projection
curl -s $BASE/analytics/filings/<FILING_UUID>/readiness
```

---

## 6. Database & Migrations

Flyway migrations in `src/main/resources/db/migration`:

| Migration | Adds |
|---|---|
| `V1` | spine: identity, tenancy, RBAC, engagements, auth, consent, hash-chained audit log |
| `V2` | documents, pages, extraction, `extracted_fact`, fact history + graph, AI jobs |
| `V3` | registry snapshots/consent, rules + rule sets + evaluations, capital structure |
| `V4` | generation: section templates, draft sections, section versions |
| `V5` | consistency checks + comparison defs; verification runs + claim checks |
| `V6` | review exceptions, section approvals, comments; export jobs + artifacts |
| `V7` | **filing** + status history, **issuer** + parties, **merchant banker** + mandates, **workflow** (definitions/instances/SLA timers), **notification** (+ preferences + delivery attempts) |
| `V8` | **questionnaire** definitions + responses |

Row-Level Security policies are scaffolded on tenant-scoped tables (`organization_id`); production
enablement steps are documented in the `V1` migration header.

To reset local data: `docker compose down -v` (drops the volumes), then `docker compose up -d`.

---

## 7. Verifying It Works

1. **Tests** (no infra): `./mvnw test` → `BUILD SUCCESS`, 55 tests. This includes:
   - Spring Modulith `verify()` — no cyclic deps, no illegal cross-module `internal` access.
   - ArchUnit `ModuleBoundaryTest` — `internal` packages are not imported across modules.
   - Unit tests for money, UUIDv7, audit hash chain, TOTP, rule/cap-table/verification logic,
     the filing state machine, CIN validation, workflow guards, and questionnaire→fact materialization.
2. **Boot + health** (with infra): `docker compose up -d` then `./mvnw spring-boot:run`, and confirm
   `GET /actuator/health` returns `UP` (Flyway `V1`–`V8` applied cleanly, seeders ran).

---

## 8. Troubleshooting

| Symptom | Cause / Fix |
|---|---|
| `JAVA_HOME ... is not defined correctly` / `cd: .../jdk: No such file` | `JAVA_HOME` points at the non-existent `...\Java\jdk`. Set it to `...\Java\jdk-23` (see §1). |
| `mvnw: command not found` (Git Bash) | Run from the repo root and use `./mvnw`; on PowerShell use `.\mvnw.cmd`. |
| App fails at startup with a Flyway/JDBC error | Postgres isn't up yet. `docker compose ps` → wait for `postgres` healthy, then retry. |
| `503` on API calls | Redis session store is unreachable — the platform fails **closed** by design (never fail-open on sessions). Start Redis. |
| Schema validation error on boot | You have an old DB from a prior schema. `docker compose down -v` to reset, then start again. |
| Port already in use (8080/5432/6379/5672) | Stop the conflicting process or override the port env var (§4). |

---

## 9. Module Status

All 23 modules from the design's component view (§2.4) are present:

`shared`, `audit`, `organization`, `user`, `auth`, `issuer`, `merchantbanker`, `filing`, `document`,
`extraction`, `evidence`, `registry`, `ruleengine`, `consistency`, `capitalstructure`, `generation`,
`verification`, `workflow`, `review`, `notification`, `export`, `analytics`, `aiintegration`.

The Python AI worker fleet (OCR/extraction/embeddings/narrative) is a separate deployable reachable
only over the RabbitMQ job contract (design §2.3) and is not part of this Java build.
