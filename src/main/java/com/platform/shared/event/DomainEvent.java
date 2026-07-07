package com.platform.shared.event;

import java.time.Instant;
import java.util.UUID;

/**
 * Marker for every domain event a module publishes.
 *
 * <p>Events carry the correlation/causation metadata that lets a single document be traced from
 * upload through the queues into fact persistence (design 10.3, 14). In-process listeners
 * (Spring Modulith) handle same-transaction concerns; the transactional outbox relays the same
 * events to RabbitMQ for async consumers. Every event is wrapped in an {@link EventEnvelope}
 * before it leaves the process.
 */
public interface DomainEvent {

    /** Stable, dotted event type, e.g. {@code "fact.updated"}. Used as the RabbitMQ routing key. */
    String eventType();

    /** Envelope schema version — lets consumers evolve without breaking older producers. */
    default int schemaVersion() {
        return 1;
    }

    /** Filing this event concerns, or {@code null} for tenant-wide/system events. */
    UUID filingId();

    /** Owning tenant, or {@code null} for platform-internal events. */
    UUID organizationId();

    default Instant occurredAt() {
        return Instant.now();
    }
}
