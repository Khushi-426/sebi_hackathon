/**
 * Issuer module — the issuer company master and party registries (§3.4).
 *
 * <p>Owns the issuer entity (CIN/PAN/GSTIN, incorporation, registered office) and the promoter,
 * director, and group-company registries — because <i>who</i> a party is is a legal artifact that
 * registry pulls and litigation screening key off. CIN is format-validated before any dependent
 * registry pull so a typo cannot cascade into wrong data. Party facts flow to the evidence module as
 * {@code extracted_fact} rows; consumers see only {@code IssuerRef}/DTOs.
 */
@org.springframework.modulith.ApplicationModule(displayName = "Issuer")
package com.platform.issuer;
