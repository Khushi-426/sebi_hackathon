/**
 * Auth module — authentication, session issuance, and the {@code CurrentPrincipal} resolver
 * (design 3.1).
 *
 * <p>Passwords are hashed with Argon2id. Sessions are <b>opaque, revocable tokens held in Redis</b>,
 * not stateless JWTs: a platform holding promoter KYC must be able to revoke access instantly.
 * The DB keeps only session metadata for audit. On a Redis outage the module fails <i>closed</i>
 * (503) — availability is sacrificed before integrity, always (design 15).
 *
 * <p>MFA (TOTP) is mandatory for merchant-banker and platform-admin roles; enforcement is in code.
 */
@org.springframework.modulith.ApplicationModule(displayName = "Auth")
package com.platform.auth;
