-- =====================================================================================
-- V5__consistency_and_verification.sql
--
-- Adds tables for:
--   1. Consistency plane (§3.12, §4.2): cross-source triangulation definitions and check instances
--   2. Verification plane (§3.15, §4.2): automated G4 document binder gates and claim checks
--
-- Follows design doc conventions (§4.1, §4.2):
--   - UUIDv7 primary keys, UTC timestamptz
--   - Optimistic locking via version bigint
--   - Soft deletes where applicable
--   - Tenant isolation via organization_id + Row-Level Security
-- =====================================================================================

-- =====================================================================================
-- 1. COMPARISON DEFINITION (§3.12, §4.2)
-- =====================================================================================

create table comparison_definition (
    id               uuid          primary key,
    version          bigint        not null default 0,
    created_at       timestamptz   not null,
    updated_at       timestamptz   not null,
    check_code       varchar(64)   not null,  -- DEBT_TRIANGULATION, LITIGATION_TRIANGULATION, RPT_TRIANGULATION, HEADCOUNT_TRIANGULATION
    check_name       varchar(128)  not null,
    source_a_type    varchar(64)   not null,  -- FINANCIAL_STATEMENT, PAS3, QUESTIONNAIRE, etc.
    source_b_type    varchar(64)   not null,  -- MCA21_CHARGES, ECOURTS, EPFO, GSTN, etc.
    tolerance_type   varchar(32)   not null,  -- PERCENTAGE, ABSOLUTE, EXACT_MATCH
    tolerance_value  numeric(10,4),
    severity         varchar(32)   not null,  -- BLOCKING, WARNING, INFO
    active           boolean       not null default true,
    constraint uk_comparison_definition_code unique (check_code)
);

create index ix_comparison_definition_active on comparison_definition (active);


-- =====================================================================================
-- 2. CONSISTENCY CHECK (§3.12, §4.2)
-- =====================================================================================

create table consistency_check (
    id               uuid          primary key,
    version          bigint        not null default 0,
    created_at       timestamptz   not null,
    updated_at       timestamptz   not null,
    organization_id  uuid          not null references organization (id),
    filing_id        uuid          not null references filing (id),
    check_code       varchar(64)   not null references comparison_definition (check_code),
    source_a_fact_id uuid,
    source_a_value   varchar(512),
    source_b_ref     varchar(512),
    source_b_value   varchar(512),
    delta_value      numeric(20,2),
    delta_percentage numeric(10,4),
    status           varchar(32)   not null default 'RAISED',  -- RAISED, EXPLAINED, RESOLVED, DISMISSED
    explanation      text,
    resolved_by      uuid,
    resolved_at      timestamptz,
    deleted_at       timestamptz
);

create index ix_consistency_check_filing_status on consistency_check (filing_id, status) where deleted_at is null;
create index ix_consistency_check_org on consistency_check (organization_id);
create index ix_consistency_check_code on consistency_check (check_code);


-- =====================================================================================
-- 3. VERIFICATION RUN (§3.15, §4.2)
-- =====================================================================================

create table verification_run (
    id                 uuid          primary key,
    version            bigint        not null default 0,
    created_at         timestamptz   not null,
    updated_at         timestamptz   not null,
    organization_id    uuid          not null references organization (id),
    filing_id          uuid          not null references filing (id),
    section_version_id uuid          not null references section_version (id) on delete cascade,
    status             varchar(32)   not null default 'RUNNING',  -- RUNNING, PASSED, FAILED, ERROR
    total_claims       int           not null default 0,
    passed_claims      int           not null default 0,
    failed_claims      int           not null default 0,
    executed_at        timestamptz   not null,
    execution_time_ms  bigint        not null default 0
);

create index ix_verification_run_section on verification_run (section_version_id, status);
create index ix_verification_run_filing on verification_run (filing_id);
create index ix_verification_run_org on verification_run (organization_id);


-- =====================================================================================
-- 4. CLAIM CHECK (§3.15, §4.2)
-- =====================================================================================

create table claim_check (
    id                    uuid          primary key,
    version               bigint        not null default 0,
    created_at            timestamptz   not null,
    updated_at            timestamptz   not null,
    organization_id       uuid          not null references organization (id),
    verification_run_id   uuid          not null references verification_run (id) on delete cascade,
    claim_text            varchar(1024) not null,
    claim_type            varchar(32)   not null,  -- NUMBER, DATE, TERM
    claimed_value         varchar(256)  not null,
    matched_fact_id       uuid,
    fact_value            varchar(256),
    normalization_applied varchar(128),
    status                varchar(32)   not null,  -- PASSED, UNRESOLVED, FORMAT_MISMATCH
    failure_reason        varchar(512)
);

create index ix_claim_check_run_status on claim_check (verification_run_id, status);
create index ix_claim_check_org on claim_check (organization_id);


-- =====================================================================================
-- 5. ROW-LEVEL SECURITY
-- =====================================================================================

alter table consistency_check  enable row level security;
alter table verification_run   enable row level security;
alter table claim_check        enable row level security;

create policy consistency_check_tenant_isolation on consistency_check
    using (organization_id = nullif(current_setting('app.current_org', true), '')::uuid);

create policy verification_run_tenant_isolation on verification_run
    using (organization_id = nullif(current_setting('app.current_org', true), '')::uuid);

create policy claim_check_tenant_isolation on claim_check
    using (organization_id = nullif(current_setting('app.current_org', true), '')::uuid);
