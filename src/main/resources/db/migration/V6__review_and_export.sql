-- =====================================================================================
-- V6__review_and_export.sql
--
-- Adds tables for:
--   1. Review Module (§3.17, §10): unified exception queue, section approval state machine,
--      comments and annotations.
--   2. Export Module (§3.19): Form A due diligence certificates, Form G eligibility reports,
--      evidence binder generation, and cryptographic bundle hashing.
--
-- Follows design doc conventions (§4.1, §4.2):
--   - UUIDv7 primary keys, UTC timestamptz
--   - Optimistic locking via version bigint
--   - Soft deletes where applicable
--   - Tenant isolation via organization_id + Row-Level Security
-- =====================================================================================

-- =====================================================================================
-- 1. REVIEW EXCEPTION (§3.17, §10) — Unified exception queue
-- =====================================================================================

create table review_exception (
    id               uuid          primary key,
    version          bigint        not null default 0,
    created_at       timestamptz   not null,
    updated_at       timestamptz   not null,
    organization_id  uuid          not null references organization (id),
    filing_id        uuid          not null,
    exception_type   varchar(32)   not null,  -- CONSISTENCY, RULE, VERIFICATION, SLA
    reference_id     uuid          not null,  -- check/flag/rule evaluation id
    severity         varchar(32)   not null,  -- BLOCKING, WARNING
    title            varchar(256)  not null,
    description      varchar(1024),
    status           varchar(32)   not null,  -- OPEN, RESOLVED, DISMISSED
    resolved_by      uuid          references app_user (id),
    resolved_at      timestamptz,
    resolution_note  varchar(1024)
);

create index ix_review_exception_filing_status on review_exception (filing_id, status);
create index ix_review_exception_org on review_exception (organization_id);
create index ix_review_exception_ref on review_exception (reference_id);


-- =====================================================================================
-- 2. SECTION APPROVAL (§3.17, §10.2) — Immutable approval snapshots
-- =====================================================================================

create table section_approval (
    id                 uuid          primary key,
    version            bigint        not null default 0,
    created_at         timestamptz   not null,
    updated_at         timestamptz   not null,
    organization_id    uuid          not null references organization (id),
    filing_id          uuid          not null,
    draft_section_id   uuid          not null references draft_section (id),
    section_version_id uuid          not null references section_version (id),
    content_hash       varchar(64)   not null,
    role               varchar(32)   not null,  -- CA_AUDITOR, LEGAL_COUNSEL, MERCHANT_BANKER
    status             varchar(32)   not null,  -- APPROVED, CHANGES_REQUESTED, STALE
    approved_by        uuid          not null references app_user (id),
    approved_at        timestamptz   not null,
    comment            varchar(1024)
);

create index ix_section_approval_section on section_approval (draft_section_id, status);
create index ix_section_approval_org on section_approval (organization_id);


-- =====================================================================================
-- 3. REVIEW COMMENT (§3.17) — Threaded section/fact comments
-- =====================================================================================

create table review_comment (
    id                uuid          primary key,
    version           bigint        not null default 0,
    created_at        timestamptz   not null,
    updated_at        timestamptz   not null,
    organization_id   uuid          not null references organization (id),
    filing_id         uuid          not null,
    draft_section_id  uuid          not null references draft_section (id),
    fact_id           uuid,                   -- nullable, if threaded on a specific fact
    author_id         uuid          not null references app_user (id),
    author_role       varchar(32)   not null,
    content           varchar(2048) not null,
    resolved          boolean       not null default false,
    parent_comment_id uuid          references review_comment (id)
);

create index ix_review_comment_section on review_comment (draft_section_id, resolved);
create index ix_review_comment_org on review_comment (organization_id);


-- =====================================================================================
-- 4. EXPORT JOB (§3.19) — Form A/G and prospectus export trackers
-- =====================================================================================

create table export_job (
    id               uuid          primary key,
    version          bigint        not null default 0,
    created_at       timestamptz   not null,
    updated_at       timestamptz   not null,
    organization_id  uuid          not null references organization (id),
    filing_id        uuid          not null,
    export_type      varchar(32)   not null,  -- FORM_A, FORM_G, DRHP_PROSPECTUS, EVIDENCE_BINDER
    status           varchar(32)   not null,  -- PENDING, IN_PROGRESS, COMPLETED, FAILED
    artifact_s3_key  varchar(1024),
    content_hash     varchar(64),
    error_message    varchar(2048)
);

create index ix_export_job_filing on export_job (filing_id, export_type);
create index ix_export_job_org on export_job (organization_id);


-- =====================================================================================
-- 5. EXPORT ARTIFACT (§3.19) — Immutable exported document records
-- =====================================================================================

create table export_artifact (
    id               uuid          primary key,
    version          bigint        not null default 0,
    created_at       timestamptz   not null,
    updated_at       timestamptz   not null,
    organization_id  uuid          not null references organization (id),
    filing_id        uuid          not null,
    export_job_id    uuid          not null references export_job (id),
    artifact_type    varchar(32)   not null,  -- FORM_A_REPORT, FORM_G_REPORT, EVIDENCE_APPENDIX
    filename         varchar(256)  not null,
    s3_key           varchar(1024) not null,
    content_hash     varchar(64)   not null,
    summary_json     text
);

create index ix_export_artifact_job on export_artifact (export_job_id);
create index ix_export_artifact_org on export_artifact (organization_id);


-- =====================================================================================
-- 6. ROW-LEVEL SECURITY
-- =====================================================================================

alter table review_exception  enable row level security;
alter table section_approval  enable row level security;
alter table review_comment    enable row level security;
alter table export_job        enable row level security;
alter table export_artifact   enable row level security;

create policy review_exception_tenant_isolation on review_exception
    using (organization_id = nullif(current_setting('app.current_org', true), '')::uuid);

create policy section_approval_tenant_isolation on section_approval
    using (organization_id = nullif(current_setting('app.current_org', true), '')::uuid);

create policy review_comment_tenant_isolation on review_comment
    using (organization_id = nullif(current_setting('app.current_org', true), '')::uuid);

create policy export_job_tenant_isolation on export_job
    using (organization_id = nullif(current_setting('app.current_org', true), '')::uuid);

create policy export_artifact_tenant_isolation on export_artifact
    using (organization_id = nullif(current_setting('app.current_org', true), '')::uuid);
