package com.platform.shared.audit;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class AuditHashChainTest {

    @Test
    void is_deterministic() {
        String a = AuditHashChain.computeRowHash(AuditHashChain.GENESIS, "payload-1");
        String b = AuditHashChain.computeRowHash(AuditHashChain.GENESIS, "payload-1");
        assertThat(a).isEqualTo(b).hasSize(64);
    }

    @Test
    void different_payload_yields_different_hash() {
        String a = AuditHashChain.computeRowHash(AuditHashChain.GENESIS, "payload-1");
        String b = AuditHashChain.computeRowHash(AuditHashChain.GENESIS, "payload-2");
        assertThat(a).isNotEqualTo(b);
    }

    @Test
    void rejects_malformed_previous_hash() {
        assertThatThrownBy(() -> AuditHashChain.computeRowHash("too-short", "x"))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void intact_chain_verifies() {
        String[] payloads = {"row-0", "row-1", "row-2"};
        String[] prev = new String[3];
        String[] rows = new String[3];
        String expectedPrev = AuditHashChain.GENESIS;
        for (int i = 0; i < 3; i++) {
            prev[i] = expectedPrev;
            rows[i] = AuditHashChain.computeRowHash(prev[i], payloads[i]);
            expectedPrev = rows[i];
        }
        assertThat(AuditHashChain.firstBrokenLink(prev, payloads, rows)).isEqualTo(-1);
    }

    @Test
    void tampering_with_a_middle_row_is_detected() {
        String[] payloads = {"row-0", "row-1", "row-2"};
        String[] prev = new String[3];
        String[] rows = new String[3];
        String expectedPrev = AuditHashChain.GENESIS;
        for (int i = 0; i < 3; i++) {
            prev[i] = expectedPrev;
            rows[i] = AuditHashChain.computeRowHash(prev[i], payloads[i]);
            expectedPrev = rows[i];
        }
        // An attacker edits row 1's payload but cannot recompute the downstream chain.
        payloads[1] = "row-1-tampered";
        assertThat(AuditHashChain.firstBrokenLink(prev, payloads, rows)).isEqualTo(1);
    }
}
