package com.platform.workflow.internal;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.platform.shared.domain.BaseEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;

/**
 * A versioned workflow definition (§10.2). The state machine lives in {@code spec_json}; in-flight
 * instances stay pinned to the version they started on (G3 generalized to workflow).
 */
@Entity
@Table(name = "workflow_definition")
public class WorkflowDefinition extends BaseEntity {

    private static final ObjectMapper MAPPER = new ObjectMapper();

    @Column(name = "name", nullable = false, length = 128)
    private String name;

    @Column(name = "definition_version", nullable = false)
    private int definitionVersion;

    @Column(name = "spec_json", nullable = false, columnDefinition = "jsonb")
    private String specJson;

    protected WorkflowDefinition() {}

    public WorkflowDefinition(String name, int definitionVersion, String specJson) {
        this.name = name;
        this.definitionVersion = definitionVersion;
        this.specJson = specJson;
    }

    WorkflowSpec spec() {
        try {
            return MAPPER.readValue(specJson, WorkflowSpec.class);
        } catch (Exception e) {
            throw new IllegalStateException("Corrupt workflow spec for " + name + " v" + definitionVersion, e);
        }
    }

    String getName() { return name; }
    int getDefinitionVersion() { return definitionVersion; }
    String getSpecJson() { return specJson; }
}
