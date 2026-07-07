-- =====================================================================================
-- V2 — Document ingestion, evidence extraction, fact graph, AI orchestration.
--
-- Tables: source_document, document_page, extraction_schema, extraction_job,
--         field_correction, extracted_fact, fact_value_history, fact_edge,
--         prompt_version, ai_job, model_invocation.
--
-- Conventions (design 4.1): UUIDv7 primary keys, optimistic-lock `version`, UTC timestamps,
-- soft delete via `deleted_at` where applicable. Column types match the JPA mappings because
-- the app runs Hibernate in `validate` mode — schema is owned here, never by Hibernate.
-- =====================================================================================

-- ---------- Source Document (§3.7, §4.2) ----------
create table source_document (
    id                          uuid          primary key,
    version                     bigint        not null,
    created_at                  timestamptz   not null,
    updated_at                  timestamptz   not null,
    organization_id             uuid          not null references organization (id),
    filing_id                   uuid          not null,
    original_filename           varchar(512)  not null,
    doc_type                    varchar(64),                -- null until classified
    source_channel              varchar(32)   not null,     -- UPLOAD, MCA, GST, ECOURTS, EPFO, LISTS, QUESTIONNAIRE
    s3_key                      varchar(1024) not null,
    sha256                      varchar(64)   not null,
    page_count                  int,
    classification_confidence   numeric(4,3),
    status                      varchar(32)   not null,     -- RECEIVED, SCANNED, CLASSIFIED, EXTRACTING, EXTRACTED, FAILED, QUARANTINED
    quarantine_reason           varchar(512),
    deleted_at                  timestamptz
);
create unique index ux_source_document_sha
    on source_document (filing_id, sha256) where deleted_at is null;
create index ix_source_document_filing_doctype on source_document (filing_id, doc_type);
create index ix_source_document_sha256         on source_document (sha256);
create index ix_source_document_org            on source_document (organization_id);

-- ---------- Document Page (§3.7) ----------
create table document_page (
    id                   uuid          primary key,
    version              bigint        not null,
    created_at           timestamptz   not null,
    updated_at           timestamptz   not null,
    source_document_id   uuid          not null references source_document (id) on delete cascade,
    page_number          int           not null,
    rasterized_s3_key    varchar(1024),
    ocr_text_s3_key      varchar(1024),
    ocr_confidence       numeric(4,3),
    status               varchar(32)   not null     -- PENDING, RASTERIZED, OCR_COMPLETE, FAILED
);
create unique index ux_document_page_doc_page
    on document_page (source_document_id, page_number);

-- ---------- Extraction Schema (§3.8) ----------
create table extraction_schema (
    id               uuid         primary key,
    version          bigint       not null,
    created_at       timestamptz  not null,
    updated_at       timestamptz  not null,
    doc_type         varchar(64)  not null,
    schema_version   int          not null,
    field_schema     jsonb        not null,          -- JSON schema definition for this doc type
    active           boolean      not null default true
);
create unique index ux_extraction_schema_doctype_ver
    on extraction_schema (doc_type, schema_version);

-- ---------- Extraction Job (§3.8) ----------
create table extraction_job (
    id                     uuid          primary key,
    version                bigint        not null,
    created_at             timestamptz   not null,
    updated_at             timestamptz   not null,
    organization_id        uuid          not null references organization (id),
    filing_id              uuid          not null,
    source_document_id     uuid          not null references source_document (id),
    extraction_schema_id   uuid          not null references extraction_schema (id),
    status                 varchar(32)   not null,     -- PENDING, IN_PROGRESS, COMPLETED, FAILED
    started_at             timestamptz,
    completed_at           timestamptz,
    error_message          varchar(2048),
    retry_count            int           not null default 0,
    result_s3_key          varchar(1024)
);
create index ix_extraction_job_document on extraction_job (source_document_id);
create index ix_extraction_job_filing   on extraction_job (filing_id, status);

-- ---------- Field Correction (§3.8, §8.2) ----------
create table field_correction (
    id                         uuid         primary key,
    version                    bigint       not null,
    created_at                 timestamptz  not null,
    updated_at                 timestamptz  not null,
    organization_id            uuid         not null references organization (id),
    extraction_job_id          uuid         not null references extraction_job (id),
    field_name                 varchar(128) not null,
    original_value             jsonb        not null,
    corrected_value            jsonb        not null,
    corrected_by               uuid         not null references app_user (id),
    extraction_schema_version  int          not null,
    doc_type                   varchar(64)  not null
);

-- ---------- Extracted Fact (§3.9, §4.2, §5) ----------
create table extracted_fact (
    id                         uuid          primary key,
    version                    bigint        not null,
    created_at                 timestamptz   not null,
    updated_at                 timestamptz   not null,
    organization_id            uuid          not null references organization (id),
    filing_id                  uuid          not null,
    entity_type                varchar(64)   not null,     -- ISSUER, DIRECTOR, PROMOTER, GROUP_COMPANY, FILING, etc.
    entity_ref                 varchar(128),                -- e.g. a DIN, a company CIN
    field_name                 varchar(128)  not null,
    value_json                 jsonb         not null,
    value_numeric              numeric(20,2),               -- typed promotion for rule engine / cap-table use
    value_date                 date,
    value_text                 text,
    unit                       varchar(32),
    source_document_id         uuid          references source_document (id),
    source_channel             varchar(32)   not null,     -- EXTRACTION, QUESTIONNAIRE, REGISTRY
    page_number                int,
    bounding_box               jsonb,                      -- {x, y, w, h} page-normalized
    extraction_method          varchar(32),                 -- GEMINI_PRO, GEMINI_FLASH, OCR, MANUAL
    extraction_schema_version  int,
    confidence                 numeric(4,3),
    verification_status        varchar(32)   not null default 'EXTRACTED',
                                                            -- EXTRACTED, USER_CONFIRMED, CROSS_VALIDATED, PROFESSIONAL_CERTIFIED, INVALIDATED
    inconsistency_flag         boolean       not null default false,
    deleted_at                 timestamptz
);
create index ix_extracted_fact_entity       on extracted_fact (filing_id, entity_type, field_name);
create index ix_extracted_fact_source_page  on extracted_fact (source_document_id, page_number);
create index ix_extracted_fact_verification on extracted_fact (filing_id, verification_status);
create index ix_extracted_fact_value_json   on extracted_fact using gin (value_json);

-- ---------- Fact Value History (§4.2, §5) — append-only ----------
create table fact_value_history (
    id          uuid         primary key,
    created_at  timestamptz  not null,
    fact_id     uuid         not null references extracted_fact (id),
    old_value   jsonb,
    new_value   jsonb        not null,
    changed_by  uuid         not null references app_user (id),
    cause       varchar(32)  not null     -- RE_EXTRACTION, USER_CORRECTION, REGISTRY_REFRESH
);
create index ix_fact_value_history_fact on fact_value_history (fact_id, created_at);

-- ---------- Fact Edge (§6, §4.2) — append-only ----------
create table fact_edge (
    id                 uuid         primary key,
    created_at         timestamptz  not null,
    from_fact_id       uuid         references extracted_fact (id),
    from_entity_ref    varchar(128),
    to_fact_id         uuid         references extracted_fact (id),
    to_section_id      uuid,                          -- for BOUND_TO edges (section_version reference, future)
    edge_type          varchar(32)  not null,          -- DERIVED_FROM, CORROBORATES, CONTRADICTS, EVALUATED_WITH, BOUND_TO, ABOUT_PARTY, TRIGGERS
    created_by_system  varchar(64)  not null           -- which module created this edge
);
create index ix_fact_edge_from on fact_edge (from_fact_id, edge_type);
create index ix_fact_edge_to   on fact_edge (to_fact_id, edge_type);
create index ix_fact_edge_type on fact_edge (edge_type);

-- ---------- Prompt Version (§3.22, §11.2) — immutable ----------
create table prompt_version (
    id            uuid         primary key,
    created_at    timestamptz  not null,
    name          varchar(128) not null,
    prompt_type   varchar(64)  not null,               -- SYSTEM_FRAME, TASK_TEMPLATE, OUTPUT_SCHEMA
    content       text         not null,
    content_hash  varchar(64)  not null,
    doc_type      varchar(64),                          -- null for generic prompts
    active        boolean      not null default true
);
create unique index ux_prompt_version_name_hash
    on prompt_version (name, content_hash);

-- ---------- AI Job (§3.22) ----------
create table ai_job (
    id                   uuid          primary key,
    version              bigint        not null,
    created_at           timestamptz   not null,
    updated_at           timestamptz   not null,
    organization_id      uuid          not null references organization (id),
    filing_id            uuid          not null,
    job_type             varchar(64)   not null,     -- CLASSIFY, EXTRACT, EMBED, NARRATE, CLAIM_EXTRACT
    source_document_id   uuid          references source_document (id),
    prompt_version_id    uuid          references prompt_version (id),
    status               varchar(32)   not null,     -- PENDING, DISPATCHED, IN_PROGRESS, COMPLETED, FAILED, DLQ
    dispatched_at        timestamptz,
    completed_at         timestamptz,
    error_message        varchar(2048),
    retry_count          int           not null default 0,
    result_payload       jsonb
);
create index ix_ai_job_filing  on ai_job (filing_id, job_type, status);
create index ix_ai_job_document on ai_job (source_document_id);

-- ---------- Model Invocation (§3.22, §11.4) — immutable ----------
create table model_invocation (
    id                uuid         primary key,
    created_at        timestamptz  not null,
    ai_job_id         uuid         not null references ai_job (id),
    model_name        varchar(128) not null,
    model_version     varchar(64),
    prompt_version_id uuid         references prompt_version (id),
    input_tokens      int,
    output_tokens     int,
    latency_ms        int,
    cost_microcents   bigint,                          -- cost in 1/10000 of a cent for precision
    temperature       numeric(3,2),
    response_status   varchar(32)  not null,           -- SUCCESS, ERROR, TIMEOUT, RATE_LIMITED
    error_detail      varchar(512)
);
create index ix_model_invocation_job   on model_invocation (ai_job_id);
create index ix_model_invocation_model on model_invocation (model_name, created_at);

-- =====================================================================================
-- Row-Level Security (design 4.1 / 13).
--
-- Same pattern as V1: policies restrict tenant-scoped tables to the organization bound
-- to the request via the `app.current_org` GUC. RLS is ENABLED (not FORCED) so the
-- schema owner used in dev operates normally. Production must run under a non-owner role.
-- =====================================================================================

alter table source_document   enable row level security;
alter table extraction_job    enable row level security;
alter table field_correction  enable row level security;
alter table extracted_fact    enable row level security;
alter table ai_job            enable row level security;

create policy source_document_tenant_isolation on source_document
    using (organization_id = nullif(current_setting('app.current_org', true), '')::uuid);

create policy extraction_job_tenant_isolation on extraction_job
    using (organization_id = nullif(current_setting('app.current_org', true), '')::uuid);

create policy field_correction_tenant_isolation on field_correction
    using (organization_id = nullif(current_setting('app.current_org', true), '')::uuid);

create policy extracted_fact_tenant_isolation on extracted_fact
    using (organization_id = nullif(current_setting('app.current_org', true), '')::uuid);

create policy ai_job_tenant_isolation on ai_job
    using (organization_id = nullif(current_setting('app.current_org', true), '')::uuid);
