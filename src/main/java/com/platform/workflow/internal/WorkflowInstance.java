package com.platform.workflow.internal;

import com.platform.shared.domain.TenantScopedEntity;
import com.platform.workflow.api.WorkflowInstanceDto;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "workflow_instance")
public class WorkflowInstance extends TenantScopedEntity {

    @Column(name = "filing_id", nullable = false)
    private UUID filingId;

    @Column(name = "definition_name", nullable = false, length = 128)
    private String definitionName;

    @Column(name = "definition_version", nullable = false)
    private int definitionVersion;

    @Column(name = "subject_ref", length = 128)
    private String subjectRef;

    @Column(name = "current_state", nullable = false, length = 64)
    private String currentState;

    @Column(name = "terminal", nullable = false)
    private boolean terminal;

    @Column(name = "state_entered_at", nullable = false)
    private Instant stateEnteredAt;

    protected WorkflowInstance() {}

    public WorkflowInstance(UUID organizationId, UUID filingId, String definitionName,
                            int definitionVersion, String subjectRef, String initialState) {
        setOrganizationId(organizationId);
        this.filingId = filingId;
        this.definitionName = definitionName;
        this.definitionVersion = definitionVersion;
        this.subjectRef = subjectRef;
        this.currentState = initialState;
        this.terminal = false;
        this.stateEnteredAt = Instant.now();
    }

    void enter(String state, boolean terminal) {
        this.currentState = state;
        this.terminal = terminal;
        this.stateEnteredAt = Instant.now();
    }

    public WorkflowInstanceDto toDto() {
        return new WorkflowInstanceDto(getId(), getOrganizationId(), filingId, definitionName,
                definitionVersion, subjectRef, currentState, terminal, stateEnteredAt, getCreatedAt());
    }

    UUID getFilingId() { return filingId; }
    String getDefinitionName() { return definitionName; }
    int getDefinitionVersion() { return definitionVersion; }
    String getCurrentState() { return currentState; }
    boolean isTerminal() { return terminal; }
    Instant getStateEnteredAt() { return stateEnteredAt; }
}
