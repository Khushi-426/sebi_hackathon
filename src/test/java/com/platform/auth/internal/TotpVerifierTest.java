package com.platform.auth.internal;

import org.junit.jupiter.api.Test;

import java.time.Instant;

import static org.assertj.core.api.Assertions.assertThat;

class TotpVerifierTest {

    // RFC 6238 Appendix B seed "12345678901234567890" (ASCII) in base32.
    private static final String SECRET = "GEZDGNBVGY3TQOJQGEZDGNBVGY3TQOJQ";

    private final TotpVerifier verifier = new TotpVerifier();

    @Test
    void accepts_the_rfc6238_reference_code() {
        // At T=59s (SHA-1) the RFC's 8-digit value is 94287082 → 6-digit truncation 287082.
        assertThat(verifier.verify(SECRET, "287082", Instant.ofEpochSecond(59))).isTrue();
    }

    @Test
    void rejects_a_wrong_code() {
        assertThat(verifier.verify(SECRET, "000000", Instant.ofEpochSecond(59))).isFalse();
    }

    @Test
    void rejects_malformed_input() {
        assertThat(verifier.verify(SECRET, "12", Instant.ofEpochSecond(59))).isFalse();
        assertThat(verifier.verify(SECRET, null, Instant.ofEpochSecond(59))).isFalse();
    }

    @Test
    void tolerates_one_step_of_clock_skew() {
        // 287082 is valid for the step covering T=59; it should still verify one step later (T=89).
        assertThat(verifier.verify(SECRET, "287082", Instant.ofEpochSecond(89))).isTrue();
    }
}
