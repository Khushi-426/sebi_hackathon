package com.platform.aiintegration.api;

/**
 * RabbitMQ topology constants (design §10.4).
 *
 * <p>Centralised here so consumers in other modules can reference queue names without
 * depending on the internal wiring.
 */
public final class QueueNames {

    private QueueNames() {
    }

    // ── Exchanges ──────────────────────────────────────────────────────────────
    public static final String TOPIC_EXCHANGE = "platform.events";
    public static final String DLQ_EXCHANGE = "platform.events.dlq";

    // ── AI work queues ─────────────────────────────────────────────────────────
    public static final String AI_CLASSIFY = "q.ai.classify";
    public static final String AI_CLASSIFY_DLQ = "q.ai.classify.dlq";

    public static final String AI_EXTRACT = "q.ai.extract";
    public static final String AI_EXTRACT_DLQ = "q.ai.extract.dlq";

    public static final String AI_EMBED = "q.ai.embed";
    public static final String AI_EMBED_DLQ = "q.ai.embed.dlq";

    public static final String AI_NARRATE = "q.ai.narrate";
    public static final String AI_NARRATE_DLQ = "q.ai.narrate.dlq";

    // ── Non-AI work queues ─────────────────────────────────────────────────────
    public static final String REGISTRY_PULL = "q.registry.pull";
    public static final String REGISTRY_PULL_DLQ = "q.registry.pull.dlq";

    public static final String RULES_EVALUATE = "q.rules.evaluate";
    public static final String RULES_EVALUATE_DLQ = "q.rules.evaluate.dlq";

    public static final String EXPORT_RENDER = "q.export.render";
    public static final String EXPORT_RENDER_DLQ = "q.export.render.dlq";

    // ── Routing key patterns ───────────────────────────────────────────────────
    public static final String RK_AI_CLASSIFY = "ai.classify.#";
    public static final String RK_AI_EXTRACT = "ai.extract.#";
    public static final String RK_AI_EMBED = "ai.embed.#";
    public static final String RK_AI_NARRATE = "ai.narrate.#";
    public static final String RK_REGISTRY_PULL = "registry.pull.#";
    public static final String RK_RULES_EVALUATE = "rules.evaluate.#";
    public static final String RK_EXPORT_RENDER = "export.render.#";
}
