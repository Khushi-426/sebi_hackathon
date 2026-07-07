-- =====================================================================================
-- V4__generation_module.sql
--
-- Adds tables for:
--   1. Generation plane (§3.14, §4.2, §9): section templates, draft sections, section versions
--
-- Follows design doc conventions (§4.1, §4.2):
--   - UUIDv7 primary keys, UTC timestamptz
--   - Optimistic locking via version bigint
--   - Soft deletes where applicable
--   - Tenant isolation via organization_id + Row-Level Security
-- =====================================================================================

-- =====================================================================================
-- 1. SECTION TEMPLATE (§3.14, §4.2, §9)
-- =====================================================================================

create table section_template (
    id                uuid          primary key,
    version           bigint        not null default 0,
    created_at        timestamptz   not null,
    updated_at        timestamptz   not null,
    section_code      varchar(64)   not null,  -- COVER_PAGE, DEFINITIONS, FORWARD_LOOKING_STATEMENTS, OFFER_PROCEDURE, AOA_PROVISIONS, DECLARATION, DISCLAIMERS
    section_class     varchar(16)   not null,  -- CLASS_A, CLASS_B, CLASS_C
    template_name     varchar(128)  not null,
    template_content  text          not null,
    active            boolean       not null default true,
    constraint uk_section_template_code unique (section_code)
);

create index ix_section_template_class on section_template (section_class, active);


-- =====================================================================================
-- 2. DRAFT SECTION (§3.14, §4.2)
-- =====================================================================================

create table draft_section (
    id                         uuid          primary key,
    version                    bigint        not null default 0,
    created_at                 timestamptz   not null,
    updated_at                 timestamptz   not null,
    organization_id            uuid          not null references organization (id),
    filing_id                  uuid          not null references filing (id),
    section_code               varchar(64)   not null,
    section_class              varchar(16)   not null,
    current_section_version_id uuid,
    review_status              varchar(32)   not null default 'DRAFT',  -- DRAFT, DATA_BOUND, VERIFICATION_PENDING, READY_FOR_REVIEW, IN_REVIEW, STALE, FINALIZED
    generation_method          varchar(32)   not null,  -- TEMPLATE_SUBSTITUTION, DATA_BINDING, LLM_ASSISTED
    deleted_at                 timestamptz
);

create unique index uk_draft_section_filing_code on draft_section (filing_id, section_code) where deleted_at is null;
create index ix_draft_section_filing_status on draft_section (filing_id, review_status);
create index ix_draft_section_org on draft_section (organization_id);


-- =====================================================================================
-- 3. SECTION VERSION (§3.14, §4.2, §9)
-- =====================================================================================

create table section_version (
    id                uuid          primary key,
    created_at        timestamptz   not null,  -- immutable content snapshot, no updated_at/version
    organization_id   uuid          not null references organization (id),
    filing_id         uuid          not null references filing (id),
    draft_section_id  uuid          not null references draft_section (id) on delete cascade,
    version_number    int           not null,
    content           text          not null,
    content_hash      varchar(64)   not null,
    evidence_fact_ids jsonb         not null default '[]',  -- array of extracted_fact UUIDs bound to this version
    prompt_version_id uuid,                                 -- null for Class A/B pure binding
    created_by        varchar(64)   not null,               -- SYSTEM or user UUID string
    constraint uk_section_version_num unique (draft_section_id, version_number)
);

create index ix_section_version_filing_section on section_version (filing_id, draft_section_id);
create index ix_section_version_hash on section_version (content_hash);


-- =====================================================================================
-- 4. ROW-LEVEL SECURITY
-- =====================================================================================

alter table draft_section   enable row level security;
alter table section_version enable row level security;

create policy draft_section_tenant_isolation on draft_section
    using (organization_id = nullif(current_setting('app.current_org', true), '')::uuid);

create policy section_version_tenant_isolation on section_version
    using (organization_id = nullif(current_setting('app.current_org', true), '')::uuid);
