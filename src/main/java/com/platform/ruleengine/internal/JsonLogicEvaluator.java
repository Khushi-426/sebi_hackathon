package com.platform.ruleengine.internal;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.Map;

/**
 * Constrained JSON expression language evaluator (JsonLogic-family) per design §7.2.
 *
 * <p>Design constraints: no loops, no user-defined functions, no I/O, no real-time clock reads.
 * Evaluates rules deterministically against an immutable input snapshot.
 */
@Component
class JsonLogicEvaluator {

    private static final ObjectMapper MAPPER = new ObjectMapper();
    static final String ENGINE_VERSION = "2.0.0-JSONLOGIC";

    public EvaluationResult evaluate(String conditionLogicJson, Map<String, Object> inputSnapshot) {
        try {
            JsonNode ruleNode = MAPPER.readTree(conditionLogicJson);
            JsonNode dataNode = MAPPER.valueToTree(inputSnapshot);

            boolean passed = evaluateNode(ruleNode, dataNode);
            return passed ? new EvaluationResult("PASS", null) : new EvaluationResult("FAIL", "Rule condition evaluated to false");
        } catch (MissingDataException e) {
            return new EvaluationResult("NEEDS_REVIEW", "Missing required fact or computed variable: " + e.getMessage());
        } catch (Exception e) {
            return new EvaluationResult("FAIL", "Evaluation error: " + e.getMessage());
        }
    }

    private boolean evaluateNode(JsonNode ruleNode, JsonNode dataNode) {
        if (ruleNode.isBoolean()) {
            return ruleNode.asBoolean();
        }
        if (!ruleNode.isObject()) {
            throw new IllegalArgumentException("Invalid rule expression node: " + ruleNode);
        }

        Map.Entry<String, JsonNode> op = ruleNode.fields().next();
        String operator = op.getKey();
        JsonNode args = op.getValue();

        return switch (operator) {
            case "and" -> evaluateAnd(args, dataNode);
            case "or" -> evaluateOr(args, dataNode);
            case "not" -> !evaluateNode(args.isArray() ? args.get(0) : args, dataNode);
            case ">" -> compareNumeric(args, dataNode) > 0;
            case ">=" -> compareNumeric(args, dataNode) >= 0;
            case "<" -> compareNumeric(args, dataNode) < 0;
            case "<=" -> compareNumeric(args, dataNode) <= 0;
            case "==" -> evaluateEquals(args, dataNode);
            case "!=" -> !evaluateEquals(args, dataNode);
            case "in" -> evaluateIn(args, dataNode);
            default -> throw new UnsupportedOperationException("Unsupported JsonLogic operator: " + operator);
        };
    }

    private boolean evaluateAnd(JsonNode args, JsonNode dataNode) {
        for (JsonNode arg : args) {
            if (!evaluateNode(arg, dataNode)) {
                return false;
            }
        }
        return true;
    }

    private boolean evaluateOr(JsonNode args, JsonNode dataNode) {
        for (JsonNode arg : args) {
            if (evaluateNode(arg, dataNode)) {
                return true;
            }
        }
        return false;
    }

    private int compareNumeric(JsonNode args, JsonNode dataNode) {
        BigDecimal val1 = resolveNumeric(args.get(0), dataNode);
        BigDecimal val2 = resolveNumeric(args.get(1), dataNode);
        return val1.compareTo(val2);
    }

    private boolean evaluateEquals(JsonNode args, JsonNode dataNode) {
        JsonNode val1 = resolveValue(args.get(0), dataNode);
        JsonNode val2 = resolveValue(args.get(1), dataNode);
        if (val1 == null && val2 == null) return true;
        if (val1 == null || val2 == null) return false;
        return val1.equals(val2);
    }

    private boolean evaluateIn(JsonNode args, JsonNode dataNode) {
        JsonNode item = resolveValue(args.get(0), dataNode);
        JsonNode collection = resolveValue(args.get(1), dataNode);
        
        if (item == null || collection == null) {
            return false;
        }
        
        if (collection.isArray()) {
            for (JsonNode element : collection) {
                if (item.equals(element)) {
                    return true;
                }
            }
            return false;
        } else if (collection.isTextual() && item.isTextual()) {
            return collection.asText().contains(item.asText());
        }
        return false;
    }

    private BigDecimal resolveNumeric(JsonNode node, JsonNode dataNode) {
        JsonNode val = resolveValue(node, dataNode);
        if (val == null || !val.isNumber()) {
            throw new MissingDataException(node.toString() + " did not resolve to a numeric value");
        }
        return val.decimalValue();
    }

    private JsonNode resolveValue(JsonNode node, JsonNode dataNode) {
        if (node.isObject() && node.has("var")) {
            String varPath = node.get("var").asText();
            JsonNode resolved = dataNode.at("/" + varPath.replace(".", "/"));
            if (resolved.isMissingNode() || resolved.isNull()) {
                throw new MissingDataException(varPath);
            }
            return resolved;
        }
        return node;
    }

    private static class MissingDataException extends RuntimeException {
        MissingDataException(String msg) {
            super(msg);
        }
    }

    record EvaluationResult(String status, String failureReason) {}
}
