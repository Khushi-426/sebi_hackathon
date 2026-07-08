package com.platform.ruleengine.internal;

import org.junit.jupiter.api.Test;

import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

class JsonLogicEvaluatorTest {

    private final JsonLogicEvaluator evaluator = new JsonLogicEvaluator();

    @Test
    void testGreaterThan() {
        String rule = "{\">\": [ {\"var\": \"fact:FINANCIAL.ebitda\"}, 10000000 ]}";
        
        var passSnapshot = Map.<String, Object>of("fact:FINANCIAL", Map.of("ebitda", 15000000));
        var resPass = evaluator.evaluate(rule, passSnapshot);
        assertThat(resPass.status()).isEqualTo("PASS");

        var failSnapshot = Map.<String, Object>of("fact:FINANCIAL", Map.of("ebitda", 5000000));
        var resFail = evaluator.evaluate(rule, failSnapshot);
        assertThat(resFail.status()).isEqualTo("FAIL");
    }

    @Test
    void testMissingData() {
        String rule = "{\">\": [ {\"var\": \"fact:FINANCIAL.ebitda\"}, 10000000 ]}";
        var emptySnapshot = Map.<String, Object>of();
        
        var result = evaluator.evaluate(rule, emptySnapshot);
        assertThat(result.status()).isEqualTo("NEEDS_REVIEW");
        assertThat(result.failureReason()).contains("Missing required fact or computed variable");
    }

    @Test
    void testInOperatorWithArray() {
        String rule = "{\"in\": [ {\"var\": \"fact:COMPANY.status\"}, [\"Active\", \"Pending\"] ]}";
        
        var passSnapshot = Map.<String, Object>of("fact:COMPANY", Map.of("status", "Active"));
        var resPass = evaluator.evaluate(rule, passSnapshot);
        assertThat(resPass.status()).isEqualTo("PASS");

        var failSnapshot = Map.<String, Object>of("fact:COMPANY", Map.of("status", "Suspended"));
        var resFail = evaluator.evaluate(rule, failSnapshot);
        assertThat(resFail.status()).isEqualTo("FAIL");
    }

    @Test
    void testInOperatorWithString() {
        String rule = "{\"in\": [ \"PRIVATE\", {\"var\": \"fact:COMPANY.name\"} ]}";
        
        var passSnapshot = Map.<String, Object>of("fact:COMPANY", Map.of("name", "SYNTHETIC SME TECHNOLOGIES PRIVATE LIMITED"));
        var resPass = evaluator.evaluate(rule, passSnapshot);
        assertThat(resPass.status()).isEqualTo("PASS");

        var failSnapshot = Map.<String, Object>of("fact:COMPANY", Map.of("name", "SYNTHETIC SME TECHNOLOGIES PUBLIC LIMITED"));
        var resFail = evaluator.evaluate(rule, failSnapshot);
        assertThat(resFail.status()).isEqualTo("FAIL");
    }
}
