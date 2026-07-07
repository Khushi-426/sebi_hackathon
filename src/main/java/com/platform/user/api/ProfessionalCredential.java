package com.platform.user.api;

/**
 * A user's professional identity. Any field may be null (not every user is credentialed), but a
 * verified value is immutable — certification is a legal act tied to a specific membership number
 * or DIN, so it must not be silently editable after the fact.
 *
 * @param caMembershipNo ICAI membership number (Chartered Accountant), nullable
 * @param csMembershipNo ICSI membership number (Company Secretary), nullable
 * @param din            Director Identification Number, nullable
 */
public record ProfessionalCredential(String caMembershipNo, String csMembershipNo, String din) {

    public static final ProfessionalCredential NONE = new ProfessionalCredential(null, null, null);

    public boolean isChartered() {
        return caMembershipNo != null && !caMembershipNo.isBlank();
    }

    public boolean isCompanySecretary() {
        return csMembershipNo != null && !csMembershipNo.isBlank();
    }
}
