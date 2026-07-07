package com.platform.shared.audit;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.HexFormat;

/**
 * Pure hash-chain primitive for the append-only audit log (design 3.20).
 *
 * <p>Each audit row carries {@code row_hash = H(prev_row_hash ‖ canonical_payload)}. Because
 * every row commits the digest of the one before it, deleting or editing any row breaks the
 * chain at that point and every row after it — tampering is detectable by a linear re-walk.
 *
 * <p>Kept pure and dependency-free in the shared kernel so it can be exhaustively unit-tested
 * (determinism, chain-break detection) without a database, and so the audit module and any
 * future verifier compute the digest identically.
 */
public final class AuditHashChain {

    /** Chain anchor for the very first row (no predecessor). */
    public static final String GENESIS = "0".repeat(64);

    private AuditHashChain() {
    }

    /**
     * Compute the hash for a row given its predecessor's hash and this row's canonical payload.
     *
     * @param prevRowHash    64-char lowercase hex of the previous row, or {@link #GENESIS}
     * @param canonicalPayload deterministic serialization of the audited row's fields
     * @return 64-char lowercase hex SHA-256 digest
     */
    public static String computeRowHash(String prevRowHash, String canonicalPayload) {
        if (prevRowHash == null || prevRowHash.length() != 64) {
            throw new IllegalArgumentException("prevRowHash must be 64 hex chars (use GENESIS for the first row)");
        }
        MessageDigest digest = sha256();
        digest.update(prevRowHash.getBytes(StandardCharsets.UTF_8));
        digest.update((byte) 0x1f); // unit separator so concatenation is unambiguous
        digest.update(canonicalPayload.getBytes(StandardCharsets.UTF_8));
        return HexFormat.of().formatHex(digest.digest());
    }

    /**
     * Re-walk a chain and return the index of the first row whose stored hash does not match the
     * recomputed hash, or {@code -1} if the whole chain verifies.
     *
     * @param prevHashes      per-row stored prev-hash values (row 0 must equal {@link #GENESIS})
     * @param canonicalPayloads per-row canonical payloads, same order/length as {@code prevHashes}
     * @param rowHashes       per-row stored row-hash values
     * @return first tampered index, or -1 if intact
     */
    public static int firstBrokenLink(String[] prevHashes, String[] canonicalPayloads, String[] rowHashes) {
        if (prevHashes.length != canonicalPayloads.length || prevHashes.length != rowHashes.length) {
            throw new IllegalArgumentException("parallel arrays must have equal length");
        }
        String expectedPrev = GENESIS;
        for (int i = 0; i < prevHashes.length; i++) {
            if (!expectedPrev.equals(prevHashes[i])) {
                return i;
            }
            String recomputed = computeRowHash(prevHashes[i], canonicalPayloads[i]);
            if (!recomputed.equals(rowHashes[i])) {
                return i;
            }
            expectedPrev = rowHashes[i];
        }
        return -1;
    }

    private static MessageDigest sha256() {
        try {
            return MessageDigest.getInstance("SHA-256");
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("SHA-256 unavailable", e);
        }
    }
}
