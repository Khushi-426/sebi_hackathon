package com.platform.workflow.api;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface WorkflowService {

    /**
     * Start an instance of {@code definitionName} for a filing subject (e.g. a draft section). The
     * instance pins the latest definition version and enters the initial state, arming its SLA timer.
     */
    WorkflowInstanceDto start(String definitionName, UUID organizationId, UUID filingId, String subjectRef);

    /**
     * Fire {@code event} on an instance. Validates that the event is a legal edge from the current
     * state and that {@code actor} satisfies the transition's role/credential guards.
     *
     * @throws IllegalStateException if the transition is illegal or a guard fails
     */
    WorkflowInstanceDto fire(UUID instanceId, String event, ActorContext actor);

    Optional<WorkflowInstanceDto> find(UUID instanceId);

    List<WorkflowInstanceDto> findByFiling(UUID filingId);

    Optional<WorkflowDefinitionDto> definition(String name);
}
