package com.platform.issuer.internal;

import java.util.regex.Pattern;

/**
 * Structural validation of an Indian Corporate Identity Number (§3.4). A CIN is 21 characters:
 * a listing-status letter, a 5-digit industry (NIC) code, a 2-letter state code, a 4-digit year,
 * a 3-letter ownership class, and a 6-digit ROC registration number, e.g.
 * {@code U74999KA2015PTC082765}. Catching a malformed CIN here stops a typo from cascading into
 * wrong registry pulls.
 */
final class CinValidator {

    private static final Pattern CIN = Pattern.compile(
            "^[LU]\\d{5}[A-Z]{2}\\d{4}[A-Z]{3}\\d{6}$");

    private CinValidator() {
    }

    static boolean isValid(String cin) {
        return cin != null && CIN.matcher(cin).matches();
    }

    static void requireValid(String cin) {
        if (!isValid(cin)) {
            throw new IllegalArgumentException("Invalid CIN format: " + cin);
        }
    }
}
