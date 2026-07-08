package com.platform.issuer.api;

import java.util.UUID;

/** Lightweight issuer handle other modules pass around without importing issuer internals. */
public record IssuerRef(UUID id, String cin, String legalName) {
}
