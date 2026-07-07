package com.platform.shared.id;

import org.junit.jupiter.api.Test;

import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

class Uuid7Test {

    @Test
    void has_version_7_and_ietf_variant() {
        UUID id = Uuid7.next();
        assertThat(id.version()).isEqualTo(7);
        assertThat(id.variant()).isEqualTo(2); // RFC 4122 / IETF
    }

    @Test
    void embeds_current_wall_clock_millis() {
        long before = System.currentTimeMillis();
        UUID id = Uuid7.next();
        long after = System.currentTimeMillis();
        assertThat(Uuid7.timestampMillis(id)).isBetween(before, after);
    }

    @Test
    void is_unique_and_time_ordered_under_burst_allocation() {
        int count = 50_000;
        Set<UUID> seen = new HashSet<>(count * 2);
        long previousTimestamp = Long.MIN_VALUE;
        for (int i = 0; i < count; i++) {
            UUID id = Uuid7.next();
            assertThat(seen.add(id)).as("uuid must be unique").isTrue();
            long ts = Uuid7.timestampMillis(id);
            assertThat(ts).as("embedded timestamp must never regress").isGreaterThanOrEqualTo(previousTimestamp);
            previousTimestamp = ts;
        }
    }
}
