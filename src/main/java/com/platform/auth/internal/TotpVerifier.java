package com.platform.auth.internal;

import org.springframework.stereotype.Component;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.nio.ByteBuffer;
import java.security.GeneralSecurityException;
import java.time.Instant;

/**
 * RFC 6238 TOTP verification (HMAC-SHA1, 30-second step, 6 digits) with a ±1-step window to
 * tolerate clock skew. Pure and self-contained so it can be unit-tested against the RFC vectors.
 */
@Component
class TotpVerifier {

    private static final int DIGITS = 6;
    private static final long STEP_SECONDS = 30;
    private static final int WINDOW = 1;
    private static final int[] POW10 = {1, 10, 100, 1_000, 10_000, 100_000, 1_000_000, 10_000_000};

    boolean verify(String base32Secret, String code, Instant now) {
        if (base32Secret == null || code == null || code.length() != DIGITS) {
            return false;
        }
        int presented;
        try {
            presented = Integer.parseInt(code);
        } catch (NumberFormatException e) {
            return false;
        }
        byte[] key = Base32.decode(base32Secret);
        long counter = now.getEpochSecond() / STEP_SECONDS;
        for (int offset = -WINDOW; offset <= WINDOW; offset++) {
            if (generate(key, counter + offset) == presented) {
                return true;
            }
        }
        return false;
    }

    private int generate(byte[] key, long counter) {
        byte[] data = ByteBuffer.allocate(Long.BYTES).putLong(counter).array();
        byte[] hash = hmacSha1(key, data);
        int offset = hash[hash.length - 1] & 0x0f;
        int binary = ((hash[offset] & 0x7f) << 24)
                | ((hash[offset + 1] & 0xff) << 16)
                | ((hash[offset + 2] & 0xff) << 8)
                | (hash[offset + 3] & 0xff);
        return binary % POW10[DIGITS];
    }

    private static byte[] hmacSha1(byte[] key, byte[] data) {
        try {
            Mac mac = Mac.getInstance("HmacSHA1");
            mac.init(new SecretKeySpec(key, "HmacSHA1"));
            return mac.doFinal(data);
        } catch (GeneralSecurityException e) {
            throw new IllegalStateException("HMAC-SHA1 unavailable", e);
        }
    }

    /** Minimal RFC 4648 base32 decoder (upper-case, no padding required). */
    static final class Base32 {
        private static final String ALPHABET = "ABCDEFGHIJKLMNOPQRSTUVWXYZ234567";

        static byte[] decode(String input) {
            String s = input.trim().replace("=", "").toUpperCase();
            java.io.ByteArrayOutputStream out = new java.io.ByteArrayOutputStream();
            int buffer = 0;
            int bitsLeft = 0;
            for (int i = 0; i < s.length(); i++) {
                int val = ALPHABET.indexOf(s.charAt(i));
                if (val < 0) {
                    throw new IllegalArgumentException("Invalid base32 character");
                }
                buffer = (buffer << 5) | val;
                bitsLeft += 5;
                if (bitsLeft >= 8) {
                    bitsLeft -= 8;
                    out.write((buffer >> bitsLeft) & 0xff);
                }
            }
            return out.toByteArray();
        }

        private Base32() {
        }
    }
}
