package com.platform.shared.event;

import com.platform.shared.id.Uuid7;

import java.time.Instant;
import java.util.UUID;

/**
 * The wire envelope every event shares (design 10.3). The {@code correlationId} doubles as the
 * OpenTelemetry trace id (design 14), so one identifier follows a document from upload through
 * RabbitMQ and the Python worker's Gemini call back to fact persistence.
 *
 * @param eventId       unique id of this emission (idempotency dedup key for consumers)
 * @param eventType     dotted type, mirrors the RabbitMQ routing key
 * @param schemaVersion envelope schema version
 * @param occurredAt    when the state change committed
 * @param filingId      filing scope, nullable
 * @param organizationId tenant scope, nullable
 * @param actorType     USER or SYSTEM
 * @param actorId       principal id
 * @param correlationId trace id threaded across the whole flow
 * @param causationId   the event/command that caused this one, nullable
 * @param payload       the concrete {@link DomainEvent}
 */
public record EventEnvelope<T extends DomainEvent>(
        UUID eventId,
        String eventType,
        int schemaVersion,
        Instant occurredAt,
        UUID filingId,
        UUID organizationId,
        String actorType,
        UUID actorId,
        UUID correlationId,
        UUID causationId,
        T payload) {

    public static <T extends DomainEvent> EventEnvelope<T> wrap(
            T event, String actorType, UUID actorId, UUID correlationId, UUID causationId) {
        return new EventEnvelope<>(
                Uuid7.next(),
                event.eventType(),
                event.schemaVersion(),
                event.occurredAt(),
                event.filingId(),
                event.organizationId(),
                actorType,
                actorId,
                correlationId != null ? correlationId : Uuid7.next(),
                causationId,
                event);
    }
}
