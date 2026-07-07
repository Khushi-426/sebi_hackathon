package com.platform.evidence.internal;

import com.platform.evidence.api.FactEdgeDto;
import com.platform.shared.id.Uuid7;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import org.hibernate.annotations.CreationTimestamp;

import java.time.Instant;
import java.util.UUID;

/**
 * A typed, directed edge in the fact graph. Append-only: edges are created and removed,
 * never mutated. No optimistic-lock version column.
 *
 * <p>Edge endpoints are flexible: from-side can be a fact id or an entity reference string;
 * to-side can be a fact id or a section id. At least one of each pair must be non-null.
 */
@Entity
@Table(name = "fact_edge")
class FactEdge {

    @Id
    @Column(name = "id", nullable = false, updatable = false)
    private UUID id = Uuid7.next();

    @Column(name = "from_fact_id")
    private UUID fromFactId;

    @Column(name = "from_entity_ref", length = 256)
    private String fromEntityRef;

    @Column(name = "to_fact_id")
    private UUID toFactId;

    @Column(name = "to_section_id")
    private UUID toSectionId;

    @Column(name = "edge_type", nullable = false, length = 64)
    private String edgeType;

    @Column(name = "created_by_system", nullable = false, length = 64)
    private String createdBySystem;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    protected FactEdge() {
    }

    /** Fact-to-fact edge. */
    static FactEdge factToFact(UUID fromFactId, UUID toFactId, String edgeType, String createdBySystem) {
        FactEdge edge = new FactEdge();
        edge.fromFactId = fromFactId;
        edge.toFactId = toFactId;
        edge.edgeType = edgeType;
        edge.createdBySystem = createdBySystem;
        return edge;
    }

    /** Fact-to-section edge. */
    static FactEdge factToSection(UUID fromFactId, UUID toSectionId, String edgeType, String createdBySystem) {
        FactEdge edge = new FactEdge();
        edge.fromFactId = fromFactId;
        edge.toSectionId = toSectionId;
        edge.edgeType = edgeType;
        edge.createdBySystem = createdBySystem;
        return edge;
    }

    /** Entity-ref-to-fact edge. */
    static FactEdge entityRefToFact(String fromEntityRef, UUID toFactId, String edgeType, String createdBySystem) {
        FactEdge edge = new FactEdge();
        edge.fromEntityRef = fromEntityRef;
        edge.toFactId = toFactId;
        edge.edgeType = edgeType;
        edge.createdBySystem = createdBySystem;
        return edge;
    }

    UUID getId() {
        return id;
    }

    UUID getFromFactId() {
        return fromFactId;
    }

    String getFromEntityRef() {
        return fromEntityRef;
    }

    UUID getToFactId() {
        return toFactId;
    }

    UUID getToSectionId() {
        return toSectionId;
    }

    String getEdgeType() {
        return edgeType;
    }

    String getCreatedBySystem() {
        return createdBySystem;
    }

    Instant getCreatedAt() {
        return createdAt;
    }

    FactEdgeDto toDto() {
        return new FactEdgeDto(id, fromFactId, fromEntityRef, toFactId, toSectionId,
                edgeType, createdBySystem, createdAt);
    }
}
