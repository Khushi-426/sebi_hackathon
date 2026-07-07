package com.platform.shared.money;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Objects;

/**
 * An immutable monetary amount in Indian rupees, stored in canonical units:
 * <b>INR absolute, scale 2</b> (paise precision), never crore/lakh.
 *
 * <p>Guardrail G2 requires every rupee figure the rule engine and cap-table math touch to be a
 * typed value, not a JSONB blob or a display string. This type is that value. The display layer
 * — and only the display layer — formats crore/lakh; storage and computation stay absolute so
 * that "₹1 crore" and "₹1,00,00,000" can never be treated as different numbers.
 *
 * <p>Backed by {@link BigDecimal}; no {@code double} ever appears in a money path.
 */
public final class Money implements Comparable<Money> {

    public static final Money ZERO = new Money(BigDecimal.ZERO.setScale(2, RoundingMode.UNNECESSARY));

    private static final BigDecimal ONE_CRORE = new BigDecimal("10000000");
    private static final BigDecimal ONE_LAKH = new BigDecimal("100000");

    private final BigDecimal amount; // always scale 2, INR absolute

    private Money(BigDecimal amount) {
        this.amount = amount;
    }

    /** From an absolute rupee amount (e.g. {@code of("14200000.00")} = ₹1.42 crore). */
    public static Money ofRupees(BigDecimal rupees) {
        Objects.requireNonNull(rupees, "rupees");
        return new Money(rupees.setScale(2, RoundingMode.HALF_UP));
    }

    public static Money ofRupees(String rupees) {
        return ofRupees(new BigDecimal(rupees));
    }

    public static Money ofRupees(long rupees) {
        return new Money(BigDecimal.valueOf(rupees).setScale(2, RoundingMode.UNNECESSARY));
    }

    /** Convenience constructors for the units humans quote; converted immediately to absolute. */
    public static Money ofCrore(BigDecimal crore) {
        return ofRupees(crore.multiply(ONE_CRORE));
    }

    public static Money ofLakh(BigDecimal lakh) {
        return ofRupees(lakh.multiply(ONE_LAKH));
    }

    public Money add(Money other) {
        return new Money(this.amount.add(other.amount));
    }

    public Money subtract(Money other) {
        return new Money(this.amount.subtract(other.amount));
    }

    /** Multiply by a dimensionless count (e.g. shares × issue price). Result rounded to paise. */
    public Money multiply(BigDecimal factor) {
        return new Money(this.amount.multiply(factor).setScale(2, RoundingMode.HALF_UP));
    }

    /** This amount as a fraction of {@code whole}, unrounded — for cap/threshold ratio checks. */
    public BigDecimal fractionOf(Money whole) {
        if (whole.amount.signum() == 0) {
            throw new ArithmeticException("Cannot compute fraction of zero");
        }
        return this.amount.divide(whole.amount, 10, RoundingMode.HALF_UP);
    }

    public boolean isGreaterThanOrEqual(Money other) {
        return this.compareTo(other) >= 0;
    }

    public boolean isLessThan(Money other) {
        return this.compareTo(other) < 0;
    }

    public boolean isNegative() {
        return amount.signum() < 0;
    }

    /** The raw absolute rupee amount at scale 2 — what persists in {@code value_numeric}. */
    public BigDecimal toRupees() {
        return amount;
    }

    @Override
    public int compareTo(Money other) {
        return this.amount.compareTo(other.amount);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof Money money)) {
            return false;
        }
        return amount.compareTo(money.amount) == 0;
    }

    @Override
    public int hashCode() {
        return amount.stripTrailingZeros().hashCode();
    }

    @Override
    public String toString() {
        return "INR " + amount.toPlainString();
    }
}
