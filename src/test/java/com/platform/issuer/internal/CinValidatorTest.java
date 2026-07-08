package com.platform.issuer.internal;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** CIN format validation (§3.4) — stops a typo cascading into wrong registry pulls. */
class CinValidatorTest {

    @Test
    void accepts_well_formed_cins() {
        assertTrue(CinValidator.isValid("U74999KA2015PTC082765"));
        assertTrue(CinValidator.isValid("L17110MH1973PLC019786"));
    }

    @Test
    void rejects_malformed_cins() {
        assertFalse(CinValidator.isValid(null));
        assertFalse(CinValidator.isValid(""));
        assertFalse(CinValidator.isValid("74999KA2015PTC082765"));      // missing listing letter
        assertFalse(CinValidator.isValid("U74999KA2015PTC08276"));      // 20 chars
        assertFalse(CinValidator.isValid("X74999KA2015PTC082765"));     // invalid listing letter
        assertFalse(CinValidator.isValid("U7499KA2015PTC0827655"));     // wrong digit grouping
    }

    @Test
    void requireValid_throws_on_bad_input() {
        assertThrows(IllegalArgumentException.class, () -> CinValidator.requireValid("nope"));
    }
}
