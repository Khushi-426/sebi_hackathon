package com.platform.evidence.api;

import java.util.List;
import java.util.UUID;

/**
 * The fact graph — typed, directed edges between facts, between facts and sections, and
 * between entity references and facts. Edges are append-only; they can be removed but
 * never mutated.
 *
 * <p>Two traversal patterns:
 * <ul>
 *     <li>{@link #findDependents} — forward: "what depends on this fact?"
 *     <li>{@link #findProvenance} — reverse: "where did this fact come from?"
 * </ul>
 */
public interface FactGraphService {

    /** Add a directed edge from one fact to another (e.g. DERIVED_FROM, SUMS_TO). */
    void addEdge(UUID fromFactId, UUID toFactId, String edgeType, String createdBySystem);

    /** Add a directed edge from a fact to a section (e.g. POPULATES). */
    void addEdgeToSection(UUID fromFactId, UUID toSectionId, String edgeType, String createdBySystem);

    /** Add a directed edge from a logical entity reference string to a fact. */
    void addEdgeByEntityRef(String fromEntityRef, UUID toFactId, String edgeType, String createdBySystem);

    /** Forward traversal: all edges where {@code factId} is the source. */
    List<FactEdgeDto> findDependents(UUID factId);

    /** Reverse traversal: all edges where {@code factId} is the target. */
    List<FactEdgeDto> findProvenance(UUID factId);

    /** Remove an edge by its primary key. */
    void removeEdge(UUID edgeId);
}
