package com.platform.aiintegration.internal;

public record AiJobResultRequest(
        String resultPayload,
        String modelName,
        String modelVersion,
        int inputTokens,
        int outputTokens,
        int latencyMs,
        long costMicrocents
) {}
