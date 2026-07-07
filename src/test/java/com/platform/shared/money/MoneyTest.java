package com.platform.shared.money;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;

class MoneyTest {

    @Test
    void crore_and_lakh_convert_to_the_same_absolute_rupees() {
        // "₹1 crore" and "₹1,00,00,000" must be the same number (guardrail G2 normalization).
        assertThat(Money.ofCrore(new BigDecimal("1"))).isEqualTo(Money.ofRupees("10000000.00"));
        assertThat(Money.ofLakh(new BigDecimal("142"))).isEqualTo(Money.ofCrore(new BigDecimal("1.42")));
    }

    @Test
    void add_and_subtract_are_exact() {
        Money a = Money.ofRupees("14200000.55");
        Money b = Money.ofRupees("0.45");
        assertThat(a.add(b)).isEqualTo(Money.ofRupees("14200001.00"));
        assertThat(a.subtract(b)).isEqualTo(Money.ofRupees("14200000.10"));
    }

    @Test
    void fraction_of_supports_ofs_cap_style_checks() {
        Money sale = Money.ofCrore(new BigDecimal("2"));
        Money issue = Money.ofCrore(new BigDecimal("10"));
        assertThat(sale.fractionOf(issue)).isEqualByComparingTo("0.2000000000");
        assertThat(sale.fractionOf(issue).compareTo(new BigDecimal("0.20")) <= 0).isTrue();
    }

    @Test
    void comparisons_behave() {
        assertThat(Money.ofCrore(new BigDecimal("1")).isGreaterThanOrEqual(Money.ofRupees("10000000.00"))).isTrue();
        assertThat(Money.ofRupees("5.00").isLessThan(Money.ofRupees("5.01"))).isTrue();
        assertThat(Money.ZERO.subtract(Money.ofRupees("1.00")).isNegative()).isTrue();
    }
}
