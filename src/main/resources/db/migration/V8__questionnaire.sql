-- =====================================================================================
-- V8__questionnaire.sql
--
-- Issuer questionnaire engine (§3.4): versioned questionnaire definitions and submitted
-- responses. Answers are materialized into extracted_fact rows (source_channel = QUESTIONNAIRE)
-- by the evidence module on the QuestionnaireAnswered event — this table stores the raw
-- submission for audit and re-materialization.
--
-- Conventions (§4.1): UUIDv7 PKs, UTC timestamptz, optimistic-lock version, tenant isolation.
-- =====================================================================================

create table questionnaire_definition (
    id                 uuid          primary key,
    version            bigint        not null default 0,
    created_at         timestamptz   not null,
    updated_at         timestamptz   not null,
    code               varchar(64)   not null,
    definition_version int           not null,
    title              varchar(256)  not null,
    questions_json     jsonb         not null,
    unique (code, definition_version)
);

create table questionnaire_response (
    id               uuid          primary key,
    version          bigint        not null default 0,
    created_at       timestamptz   not null,
    updated_at       timestamptz   not null,
    organization_id  uuid          not null references organization (id),
    filing_id        uuid          not null,
    issuer_id        uuid          not null references issuer (id),
    definition_code  varchar(64)   not null,
    answers_json     jsonb         not null,
    submitted_by     uuid          references app_user (id),
    submitted_at     timestamptz   not null
);

create index ix_questionnaire_response_filing on questionnaire_response (filing_id, created_at);
create index ix_questionnaire_response_org on questionnaire_response (organization_id);

-- =====================================================================================
-- ROW-LEVEL SECURITY (response is tenant-scoped; definitions are global catalog data)
-- =====================================================================================

alter table questionnaire_response enable row level security;

create policy questionnaire_response_tenant_isolation on questionnaire_response
    using (organization_id = nullif(current_setting('app.current_org', true), '')::uuid);
