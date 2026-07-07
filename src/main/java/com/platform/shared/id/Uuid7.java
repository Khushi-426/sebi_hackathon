package com.platform.shared.id;

import java.security.SecureRandom;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicLong;

/**
 * UUIDv7 generator (RFC 9562): a 48-bit Unix-millis timestamp prefix followed by random bits.
 *
 * <p>Chosen as the primary-key strategy platform-wide (design 4.1): time-ordered for index
 * locality, without exposing a sequence-derived business quantity in URLs the way a bigint
 * identity column would.
 *
 * <p>This implementation is monotonic within a JVM. When several ids are minted in the same
 * millisecond, a per-millisecond counter is packed into the 12-bit {@code rand_a} field so
 * ordering never regresses under burst allocation; if that counter overflows, or the wall
 * clock steps backwards, the effective timestamp is borrowed forward so ids stay ascending.
 * Thread-safe.
 */
public final class Uuid7 {

    private static final SecureRandom RANDOM = new SecureRandom();
    private static final long COUNTER_MASK = 0x0FFFL; // 12 bits available in rand_a

    /** Packed state: high 52 bits = effective millis, low 12 bits = intra-millis counter. */
    private static final AtomicLong STATE = new AtomicLong(0);

    private Uuid7() {
    }

    /** Mint a fresh time-ordered UUIDv7. */
    public static UUID next() {
        long packed = nextPacked(System.currentTimeMillis());
        long effectiveMillis = packed >>> 12;
        long counter = packed & COUNTER_MASK;

        // MSB: [48-bit timestamp][version=0111][12-bit rand_a counter]
        long msb = (effectiveMillis & 0xFFFF_FFFF_FFFFL) << 16;
        msb |= 0x7000L;
        msb |= counter;

        // LSB: [variant=10][62 random bits]
        long lsb = RANDOM.nextLong();
        lsb &= 0x3FFF_FFFF_FFFF_FFFFL;
        lsb |= 0x8000_0000_0000_0000L;

        return new UUID(msb, lsb);
    }

    /** Extract the embedded Unix-millis timestamp from a v7 UUID (useful for audit/debug). */
    public static long timestampMillis(UUID uuid) {
        return uuid.getMostSignificantBits() >>> 16 & 0xFFFF_FFFF_FFFFL;
    }

    private static long nextPacked(long nowMillis) {
        while (true) {
            long prev = STATE.get();
            long prevMillis = prev >>> 12;
            long candidateMillis;
            long counter;
            if (nowMillis > prevMillis) {
                candidateMillis = nowMillis;
                counter = 0;
            } else {
                // Clock stalled or went backwards: hold the higher millis, advance the counter.
                candidateMillis = prevMillis;
                counter = (prev & COUNTER_MASK) + 1;
                if (counter > COUNTER_MASK) {
                    candidateMillis = prevMillis + 1; // borrow the next millisecond
                    counter = 0;
                }
            }
            long next = (candidateMillis << 12) | counter;
            if (STATE.compareAndSet(prev, next)) {
                return next;
            }
        }
    }
}
