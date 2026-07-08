-- =====================================================================================
-- V3__registry_rules_capstructure.sql
--
-- Adds tables for:
--   1. Registry plane (data-rail adapters, consent records, adapter health monitoring)
--   2. Rule Engine plane (versioned SEBI ICDR rule catalog, rule sets, evaluations)
--   3. Capital Structure plane (allotment roll-forward events, cap table snapshots, shareholders)
--
-- Follows design doc conventions (§4.1, §4.2, §7):
--   - UUIDv7 primary keys, UTC timestamptz
--   - Optimistic locking via version bigint
--   - Soft deletes where applicable
--   - Tenant isolation via organization_id + Row-Level Security
-- =====================================================================================

-- =====================================================================================
-- 1. REGISTRY PLANE (§3.10, §4.2)
-- =====================================================================================

create table registry_snapshot (
    id                uuid          primary key,
    version           bigint        not null,
    created_at        timestamptz   not null,
    updated_at        timestamptz   not null,
    organization_id   uuid          not null references organization (id),
    filing_id         uuid          references filing (id),
    issuer_id         uuid          not null references issuer (id),
    source            varchar(32)   not null,  -- MCA21, GSTN, ECOURTS, RBI_WILFUL, SEBI_DEBARRED, UDYAM, IP_INDIA
    pulled_at         timestamptz   not null,
    payload_s3_key    varchar(1024) not null,
    payload_hash      varchar(64)   not null,
    diff_from_previous jsonb,
    status            varchar(32)   not null,  -- SUCCESS, FAILED, STALE
    deleted_at        timestamptz
);
create index ix_registry_snapshot_issuer_source on registry_snapshot (issuer_id, source, pulled_at desc);
create index ix_registry_snapshot_filing on registry_snapshot (filing_id) where filing_id is not null;

create table consent_record (
    id                uuid          primary key,
    version           bigint        not null,
    created_at        timestamptz   not null,
    updated_at        timestamptz   not null,
    organization_id   uuid          not null references organization (id),
    issuer_id         uuid          not null references issuer (id),
    scope             varchar(64)   not null,  -- GSTN_TURNOVER, GSTN_FILINGS, ITR, BANK_STATEMENTS
    granted_by        uuid          not null references app_user (id),
    granted_at        timestamptz   not null,
    expires_at        timestamptz   not null,
    revoked_at        timestamptz,
    consent_artifact_s3_key varchar(1024),
    status            varchar(32)   not null,  -- ACTIVE, EXPIRED, REVOKED
    deleted_at        timestamptz
);
create index ix_consent_record_issuer_scope on consent_record (issuer_id, scope, expires_at desc);

create table adapter_health (
    id                uuid          primary key,
    version           bigint        not null,
    created_at        timestamptz   not null,
    updated_at        timestamptz   not null,
    adapter_name      varchar(64)   not null unique,
    status            varchar(32)   not null,  -- UP, DOWN, DEGRADED, SCHEMA_DRIFT
    last_probe_at     timestamptz   not null,
    error_message     varchar(1024),
    consecutive_failures int        not null default 0
);
create index ix_adapter_health_status on adapter_health (status);


-- =====================================================================================
-- 2. RULE ENGINE PLANE (§3.11, §4.2, §7)
-- =====================================================================================

create table rule (
    id                uuid          primary key,
    version           bigint        not null,
    created_at        timestamptz   not null,
    updated_at        timestamptz   not null,
    rule_code         varchar(64)   not null,
    exchange_scope    varchar(32)   not null,  -- NSE_EMERGE, BSE_SME, BOTH
    category          varchar(32)   not null,  -- ELIGIBILITY, STRUCTURE, DISCLOSURE, GOVERNANCE
    severity          varchar(32)   not null,  -- BLOCKING, WARNING, INFO
    effective_from    date          not null,
    effective_to      date,                    -- null if currently effective
    citation          varchar(256)  not null,
    requirement_text  text          not null,
    condition_logic   jsonb         not null,  -- constrained JsonLogic AST
    priority          int           not null default 100,
    min_fact_status   varchar(32)   not null default 'USER_CONFIRMED',
    deleted_at        timestamptz
);
create index ix_rule_code_scope on rule (rule_code, exchange_scope);
create index ix_rule_effective on rule (exchange_scope, effective_from);

create table rule_set_version (
    id                uuid          primary key,
    version           bigint        not null,
    created_at        timestamptz   not null,
    updated_at        timestamptz   not null,
    name              varchar(128)  not null unique,
    exchange_scope    varchar(32)   not null,
    effective_date    date          not null,
    rule_ids          jsonb         not null,  -- jsonb array of rule UUIDs included in this version
    status            varchar(32)   not null,  -- DRAFT, PUBLISHED, ARCHIVED
    published_by      uuid          references app_user (id),
    published_at      timestamptz,
    deleted_at        timestamptz
);
create index ix_rule_set_version_scope_status on rule_set_version (exchange_scope, status);

create table rule_evaluation (
    id                uuid          primary key,
    version           bigint        not null,
    created_at        timestamptz   not null,
    updated_at        timestamptz   not null,
    organization_id   uuid          not null references organization (id),
    filing_id         uuid          not null references filing (id),
    rule_id           uuid          not null references rule (id),
    rule_set_version_id uuid        not null references rule_set_version (id),
    status            varchar(32)   not null,  -- PASS, FAIL, NEEDS_REVIEW, NOT_APPLICABLE
    evidence_fact_ids jsonb         not null default '[]'::jsonb, -- array of UUIDs
    input_snapshot    jsonb         not null,  -- complete input data snapshot for replayability
    evaluated_at      timestamptz   not null,
    engine_version    varchar(32)   not null,
    failure_reason    varchar(1024),
    deleted_at        timestamptz
);
create index ix_rule_evaluation_filing_status on rule_evaluation (filing_id, status);
create index ix_rule_evaluation_rule on rule_evaluation (rule_id);


-- =====================================================================================
-- 3. CAPITAL STRUCTURE PLANE (§3.13, §4.2)
-- =====================================================================================

create table shareholder (
    id                uuid          primary key,
    version           bigint        not null,
    created_at        timestamptz   not null,
    updated_at        timestamptz   not null,
    organization_id   uuid          not null references organization (id),
    filing_id         uuid          not null references filing (id),
    name              varchar(256)  not null,
    pan               varchar(10),
    party_type        varchar(32)   not null,  -- PROMOTER, PROMOTER_GROUP, PUBLIC, INSTITUTION
    director_id       uuid          references issuer_party (id),
    deleted_at        timestamptz
);
create index ix_shareholder_filing on shareholder (filing_id);

create table capital_structure_event (
    id                uuid          primary key,
    version           bigint        not null,
    created_at        timestamptz   not null,
    updated_at        timestamptz   not null,
    organization_id   uuid          not null references organization (id),
    filing_id         uuid          not null references filing (id),
    event_date        date          not null,
    event_type        varchar(32)   not null,  -- ALLOTMENT, TRANSFER, SPLIT, BONUS, BUYBACK, CONVERSION
    instrument        varchar(32)   not null,  -- EQUITY, CCPS, CCD
    quantity          bigint        not null check (quantity > 0),
    face_value        numeric(10,2) not null,
    issue_price       numeric(10,2) not null,
    consideration_type varchar(32)  not null,  -- CASH, OTHER_THAN_CASH, BONUS
    allottee_party_id uuid          references shareholder (id),
    allottee_name     varchar(256)  not null,
    source_fact_ids   jsonb         not null default '[]'::jsonb,
    deleted_at        timestamptz
);
create index ix_capital_structure_event_filing_date on capital_structure_event (filing_id, event_date asc);

create table cap_table_snapshot (
    id                uuid          primary key,
    version           bigint        not null default 0,
    created_at        timestamptz   not null,
    updated_at        timestamptz   not null,
    organization_id   uuid          not null references organization (id),
    filing_id         uuid          not null references filing (id),
    snapshot_date     date          not null,
    total_shares      bigint        not null,
    paid_up_capital   numeric(20,2) not null,
    holdings_json     jsonb         not null,  -- array of {shareholder_id, name, shares, percentage}
    promoter_holding_percentage numeric(5,2) not null
);
create index ix_cap_table_snapshot_filing_date on cap_table_snapshot (filing_id, snapshot_date desc);


-- =====================================================================================
-- 4. ROW-LEVEL SECURITY
-- =====================================================================================

alter table registry_snapshot       enable row level security;
alter table consent_record          enable row level security;
alter table rule_evaluation         enable row level security;
alter table shareholder             enable row level security;
alter table capital_structure_event enable row level security;
alter table cap_table_snapshot      enable row level security;

create policy registry_snapshot_tenant_isolation on registry_snapshot
    using (organization_id = nullif(current_setting('app.current_org', true), '')::uuid);

create policy consent_record_tenant_isolation on consent_record
    using (organization_id = nullif(current_setting('app.current_org', true), '')::uuid);

create policy rule_evaluation_tenant_isolation on rule_evaluation
    using (organization_id = nullif(current_setting('app.current_org', true), '')::uuid);

create policy shareholder_tenant_isolation on shareholder
    using (organization_id = nullif(current_setting('app.current_org', true), '')::uuid);

create policy capital_structure_event_tenant_isolation on capital_structure_event
    using (organization_id = nullif(current_setting('app.current_org', true), '')::uuid);

create policy cap_table_snapshot_tenant_isolation on cap_table_snapshot
    using (organization_id = nullif(current_setting('app.current_org', true), '')::uuid);
