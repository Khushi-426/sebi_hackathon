package com.platform.capitalstructure.internal;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

class CapTableRollForwardEngineTest {

    private final CapTableRollForwardEngine engine = new CapTableRollForwardEngine();

    @Test
    void testCalculate_AllotmentAndBonus() {
        UUID orgId = UUID.randomUUID();
        UUID filingId = UUID.randomUUID();
        UUID promoterId = UUID.randomUUID();
        
        Shareholder promoter = new Shareholder(orgId, filingId, "Founder", "PAN123", "PROMOTER", null);
        try {
            var field = com.platform.shared.domain.BaseEntity.class.getDeclaredField("id");
            field.setAccessible(true);
            field.set(promoter, promoterId);
        } catch (Exception e) {}

        CapitalStructureEvent allotment = new CapitalStructureEvent(orgId, filingId, LocalDate.of(2020, 1, 1), "ALLOTMENT", "EQUITY", 10000, BigDecimal.TEN, BigDecimal.TEN, "CASH", promoterId, null, null);
        CapitalStructureEvent bonus = new CapitalStructureEvent(orgId, filingId, LocalDate.of(2021, 1, 1), "BONUS", "EQUITY", 10000, BigDecimal.TEN, BigDecimal.ZERO, "OTHER", promoterId, null, null);
        CapitalStructureEvent publicAllotment = new CapitalStructureEvent(orgId, filingId, LocalDate.of(2022, 1, 1), "ALLOTMENT", "EQUITY", 5000, BigDecimal.TEN, BigDecimal.valueOf(100), "CASH", null, "Public Inv", null);

        CapTableRollForwardEngine.RollForwardResult result = engine.calculate(
                List.of(allotment, bonus, publicAllotment),
                List.of(promoter),
                LocalDate.of(2023, 1, 1)
        );

        assertThat(result.totalShares()).isEqualTo(25000); // 10k + 10k + 5k
        // Paid up capital only increases on non-bonus allotments: 10k * 10 + 5k * 10 = 150000
        assertThat(result.paidUpCapital()).isEqualByComparingTo("150000");
        
        // Promoter has 20000 out of 25000 = 80%
        assertThat(result.promoterPercentage()).isEqualByComparingTo("80.00");
        assertThat(result.holdingsJson()).contains("Founder").contains("Public Inv");
    }

    @Test
    void testCalculate_BuybackAndSplit() {
        UUID orgId = UUID.randomUUID();
        UUID filingId = UUID.randomUUID();
        
        CapitalStructureEvent allotment = new CapitalStructureEvent(orgId, filingId, LocalDate.of(2020, 1, 1), "ALLOTMENT", "EQUITY", 10000, BigDecimal.TEN, BigDecimal.TEN, "CASH", null, "Inv 1", null);
        CapitalStructureEvent buyback = new CapitalStructureEvent(orgId, filingId, LocalDate.of(2021, 1, 1), "BUYBACK", "EQUITY", 2000, BigDecimal.TEN, BigDecimal.valueOf(50), "CASH", null, "Inv 1", null);
        CapitalStructureEvent split = new CapitalStructureEvent(orgId, filingId, LocalDate.of(2022, 1, 1), "SPLIT", "EQUITY", 5, BigDecimal.valueOf(2), null, "OTHER", null, null, null); // 5-for-1 split

        CapTableRollForwardEngine.RollForwardResult result = engine.calculate(
                List.of(allotment, buyback, split),
                List.of(),
                LocalDate.of(2023, 1, 1)
        );

        // 10k - 2k = 8k. 8k * 5 = 40,000 shares
        assertThat(result.totalShares()).isEqualTo(40000); 
        // Paid up capital: (10k * 10) - (2k * 10) = 80000. Split doesn't change paid up capital in this logic.
        assertThat(result.paidUpCapital()).isEqualByComparingTo("80000");
        assertThat(result.promoterPercentage()).isEqualByComparingTo("0.00");
    }
}
