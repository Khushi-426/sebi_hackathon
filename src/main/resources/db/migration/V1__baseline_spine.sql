-- =====================================================================================
-- V1 — Spine baseline: identity, tenancy, RBAC, engagements, auth, consent, audit.
--
-- Conventions (design 4.1): UUIDv7 primary keys, optimistic-lock `version`, UTC timestamps,
-- soft delete via `deleted_at` where applicable. Column types match the JPA mappings because
-- the app runs Hibernate in `validate` mode — schema is owned here, never by Hibernate.
-- =====================================================================================

-- ---------- Organization (tenant root) ----------
create table organization (
    id          uuid         primary key,
    version     bigint       not null,
    created_at  timestamptz  not null,
    updated_at  timestamptz  not null,
    name        varchar(256) not null,
    type        varchar(32)  not null,          -- MERCHANT_BANKER_FIRM | ISSUER_COMPANY
    deleted_at  timestamptz
);
create unique index ux_organization_name_type on organization (lower(name), type) where deleted_at is null;

-- ---------- Users ----------
create table app_user (
    id                uuid         primary key,
    version           bigint       not null,
    created_at        timestamptz  not null,
    updated_at        timestamptz  not null,
    organization_id   uuid         not null references organization (id),
    email             varchar(320) not null,
    display_name      varchar(256) not null,
    ca_membership_no  varchar(32),
    cs_membership_no  varchar(32),
    din               varchar(16),
    status            varchar(16)  not null,     -- ACTIVE | DEACTIVATED
    deleted_at        timestamptz
);
create unique index ux_app_user_email on app_user (lower(email));
create index ix_app_user_org on app_user (organization_id);

-- ---------- Role assignments (optionally filing-scoped) ----------
create table user_role (
    id          uuid        primary key,
    version     bigint      not null,
    created_at  timestamptz not null,
    updated_at  timestamptz not null,
    user_id     uuid        not null references app_user (id),
    role        varchar(32) not null,
    filing_id   uuid                                    -- null = org-wide role
);
create index ix_user_role_user on user_role (user_id);
-- One org-wide assignment per (user, role); filing-scoped uniqueness enforced separately.
create unique index ux_user_role_orgwide on user_role (user_id, role) where filing_id is null;
create unique index ux_user_role_filing on user_role (user_id, role, filing_id) where filing_id is not null;

-- ---------- Engagements (the ONLY cross-tenant bridge) ----------
create table engagement (
    id                       uuid        primary key,
    version                  bigint      not null,
    created_at               timestamptz not null,
    updated_at               timestamptz not null,
    merchant_banker_org_id   uuid        not null references organization (id),
    issuer_org_id            uuid        not null references organization (id),
    filing_id                uuid,
    revoked_at               timestamptz
);
-- At most one ACTIVE engagement per (mb, issuer, filing).
create unique index ux_engagement_active
    on engagement (merchant_banker_org_id, issuer_org_id, filing_id)
    where revoked_at is null;

create table engagement_role_binding (
    engagement_id  uuid        not null references engagement (id) on delete cascade,
    scope          varchar(32) not null,
    primary key (engagement_id, scope)
);

-- ---------- Auth internals ----------
create table credential (
    id             uuid         primary key,
    version        bigint       not null,
    created_at     timestamptz  not null,
    updated_at     timestamptz  not null,
    user_id        uuid         not null unique references app_user (id),
    password_hash  varchar(256) not null            -- Argon2id encoded hash, never the password
);

create table session_metadata (
    id               uuid        primary key,       -- == the session id referenced by Redis + audit
    version          bigint      not null,
    created_at       timestamptz not null,
    updated_at       timestamptz not null,
    user_id          uuid        not null references app_user (id),
    organization_id  uuid        not null references organization (id),
    ip               varchar(45),
    user_agent       varchar(512),
    revoked_at       timestamptz
);
create index ix_session_user_active on session_metadata (user_id) where revoked_at is null;

create table mfa_enrollment (
    id          uuid         primary key,
    version     bigint       not null,
    created_at  timestamptz  not null,
    updated_at  timestamptz  not null,
    user_id     uuid         not null unique references app_user (id),
    secret      varchar(256) not null,              -- envelope-encrypted TOTP secret in production
    confirmed   boolean      not null
);

-- ---------- Consent (DPDP + GSTN) — schema staged ahead of its module (design 4.2) ----------
create table consent_record (
    id                uuid         primary key,
    version           bigint       not null,
    created_at        timestamptz  not null,
    updated_at        timestamptz  not null,
    issuer_id         uuid         not null,
    scope             varchar(64)  not null,
    granted_by        uuid,
    granted_at        timestamptz,
    expires_at        timestamptz,
    revoked_at        timestamptz,
    evidence_pointer  varchar(512)
);
create index ix_consent_scope on consent_record (issuer_id, scope, expires_at);

-- ---------- Audit log (append-only, hash-chained) ----------
-- `seq` gives the chain a strict total order. There is no version/updated_at: rows are immutable.
-- Production hardening (documented, applied in a later migration once a dedicated app role exists):
--   grant insert, select on audit_log to drhp_app;  revoke update, delete on audit_log from drhp_app;
create table audit_log (
    id               uuid         primary key,
    seq              bigint       generated always as identity,
    occurred_at      timestamptz  not null,
    action           varchar(32)  not null,
    actor_type       varchar(16)  not null,         -- USER | SYSTEM
    actor_id         uuid         not null,
    organization_id  uuid,
    entity_type      varchar(64),
    entity_id        uuid,
    before_digest    varchar(128),
    after_digest     varchar(128),
    sensitive_class  varchar(32),
    reason           varchar(512),
    prev_row_hash    varchar(64)  not null,
    row_hash         varchar(64)  not null
);
create unique index ux_audit_seq on audit_log (seq);
create index ix_audit_entity on audit_log (entity_type, entity_id);
create index ix_audit_org on audit_log (organization_id);

-- =====================================================================================
-- Row-Level Security scaffolding (design 4.1 / 13).
--
-- Policies restrict each tenant-scoped table to the org bound to the request via the
-- `app.current_org` GUC. RLS is ENABLED (not FORCED) here so the schema owner used in dev still
-- operates normally. PRODUCTION must: (1) run the app under a NON-owner role, (2) set
--   SET LOCAL app.current_org = '<org-uuid>'
-- at the start of every request transaction, then (3) switch these to FORCE ROW LEVEL SECURITY.
-- =====================================================================================
alter table app_user        enable row level security;
alter table user_role       enable row level security;
alter table session_metadata enable row level security;

create policy app_user_tenant_isolation on app_user
    using (organization_id = nullif(current_setting('app.current_org', true), '')::uuid);

create policy session_tenant_isolation on session_metadata
    using (organization_id = nullif(current_setting('app.current_org', true), '')::uuid);

-- user_role has no org column; it is isolated transitively through app_user via the app layer.
create policy user_role_all on user_role using (true);
