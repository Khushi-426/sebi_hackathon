package com.platform.capitalstructure.internal;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * Pure deterministic Java cap-table roll-forward calculator per design §3.13 and §7.2.
 *
 * <p>Never interpolates missing events; recalculates share count, paid-up capital, and promoter
 * holdings chronologically from event history.
 */
@Component
class CapTableRollForwardEngine {

    private static final ObjectMapper MAPPER = new ObjectMapper();

    public RollForwardResult calculate(List<CapitalStructureEvent> events, List<Shareholder> shareholders, LocalDate asOfDate) {
        Map<UUID, Shareholder> shareholderMap = shareholders.stream()
                .collect(Collectors.toMap(Shareholder::getId, Function.identity()));

        Map<UUID, Long> holderShares = new HashMap<>();
        Map<String, Long> unmappedHolderShares = new HashMap<>();
        BigDecimal totalPaidUpCapital = BigDecimal.ZERO;
        long totalShares = 0;

        for (CapitalStructureEvent event : events) {
            if (event.getEventDate().isAfter(asOfDate)) {
                continue;
            }

            long qty = event.getQuantity();
            BigDecimal nominalAdd = event.getFaceValue().multiply(BigDecimal.valueOf(qty));

            switch (event.getEventType()) {
                case "ALLOTMENT", "BONUS", "CONVERSION" -> {
                    totalShares += qty;
                    if (!"BONUS".equals(event.getEventType())) {
                        totalPaidUpCapital = totalPaidUpCapital.add(nominalAdd);
                    }
                    addShares(holderShares, unmappedHolderShares, event.getAllotteePartyId(), event.getAllotteeName(), qty);
                }
                case "BUYBACK" -> {
                    totalShares -= qty;
                    totalPaidUpCapital = totalPaidUpCapital.subtract(nominalAdd);
                    addShares(holderShares, unmappedHolderShares, event.getAllotteePartyId(), event.getAllotteeName(), -qty);
                }
                case "SPLIT" -> {
                    // Simulates 2-for-1 or N-for-1 split where quantity represents the multiplier ratio
                    long multiplier = qty > 1 ? qty : 2;
                    totalShares *= multiplier;
                    for (Map.Entry<UUID, Long> entry : holderShares.entrySet()) {
                        holderShares.put(entry.getKey(), entry.getValue() * multiplier);
                    }
                    for (Map.Entry<String, Long> entry : unmappedHolderShares.entrySet()) {
                        unmappedHolderShares.put(entry.getKey(), entry.getValue() * multiplier);
                    }
                }
                default -> {
                    // TRANSFER or other non-dilutive event: net share count unchanged
                    addShares(holderShares, unmappedHolderShares, event.getAllotteePartyId(), event.getAllotteeName(), qty);
                }
            }
        }

        long promoterShares = 0;
        List<Map<String, Object>> holdingsList = new ArrayList<>();

        for (Map.Entry<UUID, Long> entry : holderShares.entrySet()) {
            Shareholder sh = shareholderMap.get(entry.getKey());
            String name = sh != null ? sh.getName() : "Unknown Shareholder";
            String partyType = sh != null ? sh.getPartyType() : "PUBLIC";
            long shares = entry.getValue();

            if ("PROMOTER".equals(partyType) || "PROMOTER_GROUP".equals(partyType)) {
                promoterShares += shares;
            }

            BigDecimal pct = totalShares > 0
                    ? BigDecimal.valueOf(shares).multiply(BigDecimal.valueOf(100)).divide(BigDecimal.valueOf(totalShares), 2, RoundingMode.HALF_UP)
                    : BigDecimal.ZERO;

            Map<String, Object> h = new HashMap<>();
            h.put("shareholderId", entry.getKey());
            h.put("name", name);
            h.put("partyType", partyType);
            h.put("shares", shares);
            h.put("percentage", pct);
            holdingsList.add(h);
        }

        for (Map.Entry<String, Long> entry : unmappedHolderShares.entrySet()) {
            long shares = entry.getValue();
            BigDecimal pct = totalShares > 0
                    ? BigDecimal.valueOf(shares).multiply(BigDecimal.valueOf(100)).divide(BigDecimal.valueOf(totalShares), 2, RoundingMode.HALF_UP)
                    : BigDecimal.ZERO;

            Map<String, Object> h = new HashMap<>();
            h.put("shareholderId", null);
            h.put("name", entry.getKey());
            h.put("partyType", "PUBLIC");
            h.put("shares", shares);
            h.put("percentage", pct);
            holdingsList.add(h);
        }

        BigDecimal promoterPct = totalShares > 0
                ? BigDecimal.valueOf(promoterShares).multiply(BigDecimal.valueOf(100)).divide(BigDecimal.valueOf(totalShares), 2, RoundingMode.HALF_UP)
                : BigDecimal.ZERO;

        String holdingsJson;
        try {
            holdingsJson = MAPPER.writeValueAsString(holdingsList);
        } catch (Exception e) {
            holdingsJson = "[]";
        }

        return new RollForwardResult(totalShares, totalPaidUpCapital, holdingsJson, promoterPct);
    }

    private void addShares(Map<UUID, Long> holderShares, Map<String, Long> unmapped, UUID partyId, String name, long delta) {
        if (partyId != null) {
            holderShares.merge(partyId, delta, Long::sum);
        } else if (name != null) {
            unmapped.merge(name, delta, Long::sum);
        }
    }

    record RollForwardResult(long totalShares, BigDecimal paidUpCapital, String holdingsJson, BigDecimal promoterPercentage) {}
}
