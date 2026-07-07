/**
 * User module — profiles, professional identity, and role assignment (design 3.3).
 *
 * <p>Professional credentials (CA/CS membership numbers, DIN) are first-class because <i>who</i>
 * certified a fact is a legal artifact. Certification records elsewhere snapshot the credential
 * at the time of the action rather than joining a live value, so a later profile edit can never
 * rewrite history.
 *
 * <p>Roles are per-org-type templates; permissions are static. A {@code user_role} may be scoped
 * to a filing (an engagement-level role) as well as to the whole organization.
 */
@org.springframework.modulith.ApplicationModule(displayName = "User")
package com.platform.user;
