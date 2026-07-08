-- =====================================================================================
-- V7__filing_parties_workflow_notification.sql
--
-- Adds the modules that complete the design's component view (§2.4):
--   1. Filing (§3.6)          — the aggregate root: lifecycle state machine + pinned rule set.
--   2. Issuer (§3.4)          — issuer master + promoter/director/group-company party registries.
--   3. Merchant Banker (§3.5) — MB firm registry (SEBI reg + validity) + mandates.
--   4. Workflow (§10)         — versioned definitions, instances, SLA timers.
--   5. Notification (§3.18)   — notifications, per-user preferences, delivery attempts.
--
-- Conventions (§4.1): UUIDv7 PKs, UTC timestamptz, optimistic-lock version, tenant isolation via
-- organization_id + Row-Level Security on tenant-scoped tables.
-- =====================================================================================

-- =====================================================================================
-- 1. FILING (§3.6) — aggregate root
-- =====================================================================================

create table filing (
    id                       uuid          primary key,
    version                  bigint        not null default 0,
    created_at               timestamptz   not null,
    updated_at               timestamptz   not null,
    organization_id          uuid          not null references organization (id),
    issuer_id                uuid          not null,
    merchant_banker_firm_id  uuid          not null,
    exchange                 varchar(32)   not null,  -- NSE_EMERGE, BSE_SME
    project_name             varchar(256)  not null,
    start_date               date          not null,
    status                   varchar(32)   not null,  -- DRAFT .. COMPLETED/WITHDRAWN
    rule_set_version_id      uuid                     -- pinned on creation (G3); nullable until published set exists
);

create index ix_filing_org_status on filing (organization_id, status);
create index ix_filing_firm_status on filing (merchant_banker_firm_id, status);

create table filing_status_history (
    id          uuid          primary key,
    version     bigint        not null default 0,
    created_at  timestamptz   not null,
    updated_at  timestamptz   not null,
    filing_id   uuid          not null references filing (id),
    from_status varchar(32),
    to_status   varchar(32)   not null,
    actor_id    uuid          references app_user (id),
    reason      varchar(1024)
);

create index ix_filing_status_history_filing on filing_status_history (filing_id, created_at);


-- =====================================================================================
-- 2. ISSUER (§3.4) — company master + party registries
-- =====================================================================================

create table issuer (
    id                 uuid          primary key,
    version            bigint        not null default 0,
    created_at         timestamptz   not null,
    updated_at         timestamptz   not null,
    organization_id    uuid          not null references organization (id),
    cin                varchar(21)   not null unique,  -- format-validated in code
    pan                varchar(10),
    gstin              varchar(15),
    legal_name         varchar(256)  not null,
    nic_code           varchar(8),
    incorporation_date date,
    registered_office  varchar(512)
);

create index ix_issuer_org on issuer (organization_id);

create table issuer_party (
    id          uuid          primary key,
    version     bigint        not null default 0,
    created_at  timestamptz   not null,
    updated_at  timestamptz   not null,
    issuer_id   uuid          not null references issuer (id),
    party_type  varchar(32)   not null,  -- PROMOTER, DIRECTOR, GROUP_COMPANY
    name        varchar(256)  not null,
    identifier  varchar(32),             -- DIN / PAN / CIN — the registry & litigation key
    role        varchar(128)
);

create index ix_issuer_party_issuer on issuer_party (issuer_id, party_type);


-- =====================================================================================
-- 3. MERCHANT BANKER (§3.5) — firm registry + mandates
-- =====================================================================================

create table merchant_banker_firm (
    id                     uuid          primary key,
    version                bigint        not null default 0,
    created_at             timestamptz   not null,
    updated_at             timestamptz   not null,
    organization_id        uuid          not null references organization (id),
    firm_name              varchar(256)  not null,
    sebi_registration_no   varchar(64)   not null unique,
    registration_valid_to  date
);

create index ix_mb_firm_org on merchant_banker_firm (organization_id);

create table mandate (
    id                       uuid          primary key,
    version                  bigint        not null default 0,
    created_at               timestamptz   not null,
    updated_at               timestamptz   not null,
    merchant_banker_firm_id  uuid          not null references merchant_banker_firm (id),
    issuer_id                uuid          not null,
    filing_id                uuid,
    role                     varchar(64)   not null,
    status                   varchar(32)   not null
);

create index ix_mandate_firm on mandate (merchant_banker_firm_id);


-- =====================================================================================
-- 4. WORKFLOW (§10) — versioned definitions, instances, SLA timers
-- =====================================================================================

create table workflow_definition (
    id                 uuid          primary key,
    version            bigint        not null default 0,
    created_at         timestamptz   not null,
    updated_at         timestamptz   not null,
    name               varchar(128)  not null,
    definition_version int           not null,
    spec_json          jsonb         not null,
    unique (name, definition_version)
);

create table workflow_instance (
    id                 uuid          primary key,
    version            bigint        not null default 0,
    created_at         timestamptz   not null,
    updated_at         timestamptz   not null,
    organization_id    uuid          not null references organization (id),
    filing_id          uuid          not null,
    definition_name    varchar(128)  not null,
    definition_version int           not null,
    subject_ref        varchar(128),
    current_state      varchar(64)   not null,
    terminal           boolean       not null default false,
    state_entered_at   timestamptz   not null
);

create index ix_workflow_instance_filing on workflow_instance (filing_id);
create index ix_workflow_instance_org on workflow_instance (organization_id);

create table sla_timer (
    id           uuid          primary key,
    version      bigint        not null default 0,
    created_at   timestamptz   not null,
    updated_at   timestamptz   not null,
    instance_id  uuid          not null references workflow_instance (id),
    state        varchar(64)   not null,
    due_at       timestamptz   not null,
    severity     varchar(32)   not null,
    status       varchar(32)   not null  -- ARMED, BREACHED, CANCELLED
);

create index ix_sla_timer_sweep on sla_timer (status, due_at);
create index ix_sla_timer_instance on sla_timer (instance_id, status);


-- =====================================================================================
-- 5. NOTIFICATION (§3.18) — notifications, preferences, delivery attempts
-- =====================================================================================

create table notification (
    id               uuid          primary key,
    version          bigint        not null default 0,
    created_at       timestamptz   not null,
    updated_at       timestamptz   not null,
    organization_id  uuid          not null references organization (id),
    recipient_id     uuid,                    -- null = filing-broadcast
    filing_id        uuid,
    category         varchar(64)   not null,
    title            varchar(256)  not null,
    body             varchar(2048),
    read_flag        boolean       not null default false
);

create index ix_notification_recipient on notification (recipient_id, read_flag, created_at);
create index ix_notification_filing on notification (filing_id, created_at);
create index ix_notification_org on notification (organization_id);

create table notification_preference (
    id          uuid          primary key,
    version     bigint        not null default 0,
    created_at  timestamptz   not null,
    updated_at  timestamptz   not null,
    user_id     uuid          not null references app_user (id),
    category    varchar(64)   not null,
    in_app      boolean       not null default true,
    email       boolean       not null default false,
    unique (user_id, category)
);

create table delivery_attempt (
    id               uuid          primary key,
    version          bigint        not null default 0,
    created_at       timestamptz   not null,
    updated_at       timestamptz   not null,
    notification_id  uuid          not null references notification (id),
    channel          varchar(16)   not null,  -- IN_APP, EMAIL
    status           varchar(16)   not null,  -- DELIVERED, QUEUED, FAILED
    detail           varchar(512)
);

create index ix_delivery_attempt_notification on delivery_attempt (notification_id);


-- =====================================================================================
-- 6. ROW-LEVEL SECURITY (tenant-scoped tables only)
-- =====================================================================================

alter table filing               enable row level security;
alter table issuer               enable row level security;
alter table merchant_banker_firm enable row level security;
alter table workflow_instance    enable row level security;
alter table notification         enable row level security;

create policy filing_tenant_isolation on filing
    using (organization_id = nullif(current_setting('app.current_org', true), '')::uuid);

create policy issuer_tenant_isolation on issuer
    using (organization_id = nullif(current_setting('app.current_org', true), '')::uuid);

create policy mb_firm_tenant_isolation on merchant_banker_firm
    using (organization_id = nullif(current_setting('app.current_org', true), '')::uuid);

create policy workflow_instance_tenant_isolation on workflow_instance
    using (organization_id = nullif(current_setting('app.current_org', true), '')::uuid);

create policy notification_tenant_isolation on notification
    using (organization_id = nullif(current_setting('app.current_org', true), '')::uuid);
