package com.platform.shared.tenant;

import java.util.Optional;
import java.util.UUID;

/**
 * Thread-bound identity of the current request's principal and tenant.
 *
 * <p>Populated by the auth filter at the edge and read by the audit service (who did this?),
 * the Hibernate tenant filter, and the RLS session-variable setter (which tenant's rows are
 * visible?). Kept in the shared kernel so every module reads the same source of truth without
 * importing the auth module.
 *
 * <p>SYSTEM context (background jobs, event consumers) is represented by an explicit marker
 * principal rather than an empty context, so an unset context is always a bug, never a silent
 * privilege escalation.
 */
public final class TenantContext {

    /** Sentinel principal id for platform-internal work (relay, schedulers, consumers). */
    public static final UUID SYSTEM_PRINCIPAL = UUID.fromString("00000000-0000-7000-8000-000000000001");

    private static final ThreadLocal<Context> HOLDER = new ThreadLocal<>();

    private TenantContext() {
    }

    public record Context(UUID organizationId, UUID principalId, PrincipalType principalType) {
    }

    public enum PrincipalType {
        USER, SYSTEM
    }

    public static void set(UUID organizationId, UUID principalId, PrincipalType type) {
        HOLDER.set(new Context(organizationId, principalId, type));
    }

    public static void setSystem() {
        HOLDER.set(new Context(null, SYSTEM_PRINCIPAL, PrincipalType.SYSTEM));
    }

    public static Optional<Context> current() {
        return Optional.ofNullable(HOLDER.get());
    }

    /** The current context or a failure — callers on a business path must always have one. */
    public static Context require() {
        Context ctx = HOLDER.get();
        if (ctx == null) {
            throw new IllegalStateException(
                    "No TenantContext bound to this thread — refusing to proceed without a principal");
        }
        return ctx;
    }

    public static Optional<UUID> currentOrganizationId() {
        return current().map(Context::organizationId);
    }

    public static void clear() {
        HOLDER.remove();
    }
}
