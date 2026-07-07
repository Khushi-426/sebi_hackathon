package com.platform.aiintegration.internal;

import com.platform.aiintegration.api.QueueNames;
import org.springframework.amqp.core.Binding;
import org.springframework.amqp.core.BindingBuilder;
import org.springframework.amqp.core.DirectExchange;
import org.springframework.amqp.core.Queue;
import org.springframework.amqp.core.QueueBuilder;
import org.springframework.amqp.core.TopicExchange;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * RabbitMQ topology for the DRHP platform (design §10.4).
 *
 * <p>Declares a topic exchange for event routing, work queues with dead-letter queues,
 * and priority support on AI queues for interactive-vs-batch differentiation.
 *
 * <p>Topology summary:
 * <ul>
 *   <li>{@code platform.events} — main topic exchange; all work and event messages route here</li>
 *   <li>{@code platform.events.dlq} — direct exchange for dead-letter routing</li>
 *   <li>AI queues ({@code q.ai.*}) — {@code x-max-priority: 10} for priority dispatch</li>
 *   <li>Non-AI queues ({@code q.registry.pull}, {@code q.rules.evaluate}, {@code q.export.render})</li>
 * </ul>
 */
@Configuration
class RabbitMqConfig {

    // ── Exchanges ──────────────────────────────────────────────────────────────

    @Bean
    TopicExchange platformEventsExchange() {
        return new TopicExchange(QueueNames.TOPIC_EXCHANGE, true, false);
    }

    @Bean
    DirectExchange platformEventsDlqExchange() {
        return new DirectExchange(QueueNames.DLQ_EXCHANGE, true, false);
    }

    // ── AI Classify ────────────────────────────────────────────────────────────

    @Bean
    Queue aiClassifyQueue() {
        return QueueBuilder.durable(QueueNames.AI_CLASSIFY)
                .withArgument("x-dead-letter-exchange", QueueNames.DLQ_EXCHANGE)
                .withArgument("x-dead-letter-routing-key", QueueNames.AI_CLASSIFY_DLQ)
                .withArgument("x-max-priority", 10)
                .build();
    }

    @Bean
    Queue aiClassifyDlq() {
        return QueueBuilder.durable(QueueNames.AI_CLASSIFY_DLQ).build();
    }

    @Bean
    Binding aiClassifyBinding(Queue aiClassifyQueue, TopicExchange platformEventsExchange) {
        return BindingBuilder.bind(aiClassifyQueue).to(platformEventsExchange)
                .with(QueueNames.RK_AI_CLASSIFY);
    }

    @Bean
    Binding aiClassifyDlqBinding(Queue aiClassifyDlq, DirectExchange platformEventsDlqExchange) {
        return BindingBuilder.bind(aiClassifyDlq).to(platformEventsDlqExchange)
                .with(QueueNames.AI_CLASSIFY_DLQ);
    }

    // ── AI Extract ─────────────────────────────────────────────────────────────

    @Bean
    Queue aiExtractQueue() {
        return QueueBuilder.durable(QueueNames.AI_EXTRACT)
                .withArgument("x-dead-letter-exchange", QueueNames.DLQ_EXCHANGE)
                .withArgument("x-dead-letter-routing-key", QueueNames.AI_EXTRACT_DLQ)
                .withArgument("x-max-priority", 10)
                .build();
    }

    @Bean
    Queue aiExtractDlq() {
        return QueueBuilder.durable(QueueNames.AI_EXTRACT_DLQ).build();
    }

    @Bean
    Binding aiExtractBinding(Queue aiExtractQueue, TopicExchange platformEventsExchange) {
        return BindingBuilder.bind(aiExtractQueue).to(platformEventsExchange)
                .with(QueueNames.RK_AI_EXTRACT);
    }

    @Bean
    Binding aiExtractDlqBinding(Queue aiExtractDlq, DirectExchange platformEventsDlqExchange) {
        return BindingBuilder.bind(aiExtractDlq).to(platformEventsDlqExchange)
                .with(QueueNames.AI_EXTRACT_DLQ);
    }

    // ── AI Embed ───────────────────────────────────────────────────────────────

    @Bean
    Queue aiEmbedQueue() {
        return QueueBuilder.durable(QueueNames.AI_EMBED)
                .withArgument("x-dead-letter-exchange", QueueNames.DLQ_EXCHANGE)
                .withArgument("x-dead-letter-routing-key", QueueNames.AI_EMBED_DLQ)
                .withArgument("x-max-priority", 10)
                .build();
    }

    @Bean
    Queue aiEmbedDlq() {
        return QueueBuilder.durable(QueueNames.AI_EMBED_DLQ).build();
    }

    @Bean
    Binding aiEmbedBinding(Queue aiEmbedQueue, TopicExchange platformEventsExchange) {
        return BindingBuilder.bind(aiEmbedQueue).to(platformEventsExchange)
                .with(QueueNames.RK_AI_EMBED);
    }

    @Bean
    Binding aiEmbedDlqBinding(Queue aiEmbedDlq, DirectExchange platformEventsDlqExchange) {
        return BindingBuilder.bind(aiEmbedDlq).to(platformEventsDlqExchange)
                .with(QueueNames.AI_EMBED_DLQ);
    }

    // ── AI Narrate ─────────────────────────────────────────────────────────────

    @Bean
    Queue aiNarrateQueue() {
        return QueueBuilder.durable(QueueNames.AI_NARRATE)
                .withArgument("x-dead-letter-exchange", QueueNames.DLQ_EXCHANGE)
                .withArgument("x-dead-letter-routing-key", QueueNames.AI_NARRATE_DLQ)
                .withArgument("x-max-priority", 10)
                .build();
    }

    @Bean
    Queue aiNarrateDlq() {
        return QueueBuilder.durable(QueueNames.AI_NARRATE_DLQ).build();
    }

    @Bean
    Binding aiNarrateBinding(Queue aiNarrateQueue, TopicExchange platformEventsExchange) {
        return BindingBuilder.bind(aiNarrateQueue).to(platformEventsExchange)
                .with(QueueNames.RK_AI_NARRATE);
    }

    @Bean
    Binding aiNarrateDlqBinding(Queue aiNarrateDlq, DirectExchange platformEventsDlqExchange) {
        return BindingBuilder.bind(aiNarrateDlq).to(platformEventsDlqExchange)
                .with(QueueNames.AI_NARRATE_DLQ);
    }

    // ── Registry Pull ──────────────────────────────────────────────────────────

    @Bean
    Queue registryPullQueue() {
        return QueueBuilder.durable(QueueNames.REGISTRY_PULL)
                .withArgument("x-dead-letter-exchange", QueueNames.DLQ_EXCHANGE)
                .withArgument("x-dead-letter-routing-key", QueueNames.REGISTRY_PULL_DLQ)
                .build();
    }

    @Bean
    Queue registryPullDlq() {
        return QueueBuilder.durable(QueueNames.REGISTRY_PULL_DLQ).build();
    }

    @Bean
    Binding registryPullBinding(Queue registryPullQueue, TopicExchange platformEventsExchange) {
        return BindingBuilder.bind(registryPullQueue).to(platformEventsExchange)
                .with(QueueNames.RK_REGISTRY_PULL);
    }

    @Bean
    Binding registryPullDlqBinding(Queue registryPullDlq, DirectExchange platformEventsDlqExchange) {
        return BindingBuilder.bind(registryPullDlq).to(platformEventsDlqExchange)
                .with(QueueNames.REGISTRY_PULL_DLQ);
    }

    // ── Rules Evaluate ─────────────────────────────────────────────────────────

    @Bean
    Queue rulesEvaluateQueue() {
        return QueueBuilder.durable(QueueNames.RULES_EVALUATE)
                .withArgument("x-dead-letter-exchange", QueueNames.DLQ_EXCHANGE)
                .withArgument("x-dead-letter-routing-key", QueueNames.RULES_EVALUATE_DLQ)
                .build();
    }

    @Bean
    Queue rulesEvaluateDlq() {
        return QueueBuilder.durable(QueueNames.RULES_EVALUATE_DLQ).build();
    }

    @Bean
    Binding rulesEvaluateBinding(Queue rulesEvaluateQueue, TopicExchange platformEventsExchange) {
        return BindingBuilder.bind(rulesEvaluateQueue).to(platformEventsExchange)
                .with(QueueNames.RK_RULES_EVALUATE);
    }

    @Bean
    Binding rulesEvaluateDlqBinding(Queue rulesEvaluateDlq, DirectExchange platformEventsDlqExchange) {
        return BindingBuilder.bind(rulesEvaluateDlq).to(platformEventsDlqExchange)
                .with(QueueNames.RULES_EVALUATE_DLQ);
    }

    // ── Export Render ──────────────────────────────────────────────────────────

    @Bean
    Queue exportRenderQueue() {
        return QueueBuilder.durable(QueueNames.EXPORT_RENDER)
                .withArgument("x-dead-letter-exchange", QueueNames.DLQ_EXCHANGE)
                .withArgument("x-dead-letter-routing-key", QueueNames.EXPORT_RENDER_DLQ)
                .build();
    }

    @Bean
    Queue exportRenderDlq() {
        return QueueBuilder.durable(QueueNames.EXPORT_RENDER_DLQ).build();
    }

    @Bean
    Binding exportRenderBinding(Queue exportRenderQueue, TopicExchange platformEventsExchange) {
        return BindingBuilder.bind(exportRenderQueue).to(platformEventsExchange)
                .with(QueueNames.RK_EXPORT_RENDER);
    }

    @Bean
    Binding exportRenderDlqBinding(Queue exportRenderDlq, DirectExchange platformEventsDlqExchange) {
        return BindingBuilder.bind(exportRenderDlq).to(platformEventsDlqExchange)
                .with(QueueNames.EXPORT_RENDER_DLQ);
    }
}
