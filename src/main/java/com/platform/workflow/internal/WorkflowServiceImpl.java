package com.platform.workflow.internal;

import com.platform.audit.api.AuditEntry;
import com.platform.audit.api.AuditService;
import com.platform.workflow.api.ActorContext;
import com.platform.workflow.api.WorkflowDefinitionDto;
import com.platform.workflow.api.WorkflowInstanceDto;
import com.platform.workflow.api.WorkflowService;
import com.platform.workflow.events.WorkflowTransitioned;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@Transactional
class WorkflowServiceImpl implements WorkflowService {

    private final WorkflowDefinitionRepository definitionRepository;
    private final WorkflowInstanceRepository instanceRepository;
    private final SlaTimerRepository slaTimerRepository;
    private final AuditService auditService;
    private final ApplicationEventPublisher eventPublisher;

    WorkflowServiceImpl(WorkflowDefinitionRepository definitionRepository,
                        WorkflowInstanceRepository instanceRepository,
                        SlaTimerRepository slaTimerRepository,
                        AuditService auditService,
                        ApplicationEventPublisher eventPublisher) {
        this.definitionRepository = definitionRepository;
        this.instanceRepository = instanceRepository;
        this.slaTimerRepository = slaTimerRepository;
        this.auditService = auditService;
        this.eventPublisher = eventPublisher;
    }

    @Override
    public WorkflowInstanceDto start(String definitionName, UUID organizationId, UUID filingId, String subjectRef) {
        WorkflowDefinition def = definitionRepository
                .findFirstByNameOrderByDefinitionVersionDesc(definitionName)
                .orElseThrow(() -> new IllegalArgumentException("No workflow definition: " + definitionName));
        WorkflowSpec spec = def.spec();

        WorkflowInstance instance = new WorkflowInstance(organizationId, filingId, def.getName(),
                def.getDefinitionVersion(), subjectRef, spec.initialState());
        instance = instanceRepository.save(instance);

        armSlaTimer(instance, spec.state(spec.initialState()));
        auditService.record(AuditEntry.created("WORKFLOW_INSTANCE", instance.getId(),
                def.getName() + " @ " + spec.initialState()));
        return instance.toDto();
    }

    @Override
    public WorkflowInstanceDto fire(UUID instanceId, String event, ActorContext actor) {
        WorkflowInstance instance = instanceRepository.findById(instanceId)
                .orElseThrow(() -> new IllegalArgumentException("Workflow instance not found: " + instanceId));
        if (instance.isTerminal()) {
            throw new IllegalStateException("Instance is terminal: " + instanceId);
        }
        WorkflowSpec spec = loadSpec(instance);
        String from = instance.getCurrentState();

        WorkflowSpec.Transition t = spec.transition(from, event);
        if (t == null) {
            auditService.record(AuditEntry.transition("WORKFLOW_INSTANCE", instanceId,
                    "REJECTED illegal event '" + event + "' from state " + from));
            throw new IllegalStateException("Illegal event '" + event + "' from state '" + from + "'");
        }
        // Guard evaluation — the mechanical enforcement of human authority (G4/G5).
        if (!actor.hasRole(t.requiredRole())) {
            throw new IllegalStateException("Actor lacks required role '" + t.requiredRole() + "' for event " + event);
        }
        if (!actor.hasCredential(t.requiredCredential())) {
            throw new IllegalStateException("Actor lacks required credential '" + t.requiredCredential() + "'");
        }

        // Cancel the outgoing state's SLA, enter the new state, arm the new SLA.
        cancelSlaTimers(instanceId);
        WorkflowSpec.State target = spec.state(t.to());
        boolean terminal = target != null && target.terminal();
        instance.enter(t.to(), terminal);
        instanceRepository.save(instance);
        if (!terminal) {
            armSlaTimer(instance, target);
        }

        auditService.record(AuditEntry.transition("WORKFLOW_INSTANCE", instanceId,
                from + " --" + event + "--> " + t.to()));
        eventPublisher.publishEvent(new WorkflowTransitioned(instanceId, instance.getOrganizationId(),
                instance.getFilingId(), instance.getDefinitionName(), from, t.to(), actor.userId()));
        return instance.toDto();
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<WorkflowInstanceDto> find(UUID instanceId) {
        return instanceRepository.findById(instanceId).map(WorkflowInstance::toDto);
    }

    @Override
    @Transactional(readOnly = true)
    public List<WorkflowInstanceDto> findByFiling(UUID filingId) {
        return instanceRepository.findByFilingId(filingId).stream()
                .map(WorkflowInstance::toDto).collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<WorkflowDefinitionDto> definition(String name) {
        return definitionRepository.findFirstByNameOrderByDefinitionVersionDesc(name).map(def -> {
            WorkflowSpec spec = def.spec();
            List<WorkflowDefinitionDto.TransitionDto> transitions = spec.transitions().stream()
                    .map(t -> {
                        WorkflowSpec.State s = spec.state(t.from());
                        int slaHours = s != null ? s.slaHours() : 0;
                        return new WorkflowDefinitionDto.TransitionDto(t.event(), t.from(), t.to(),
                                t.requiredRole(), t.requiredCredential(), t.precondition(), slaHours);
                    })
                    .collect(Collectors.toList());
            List<String> states = spec.states().stream().map(WorkflowSpec.State::name).collect(Collectors.toList());
            return new WorkflowDefinitionDto(def.getName(), def.getDefinitionVersion(),
                    spec.initialState(), states, transitions);
        });
    }

    private WorkflowSpec loadSpec(WorkflowInstance instance) {
        // Instances stay pinned to their started-on definition version; find that exact row.
        return definitionRepository.findAll().stream()
                .filter(d -> d.getName().equals(instance.getDefinitionName())
                        && d.getDefinitionVersion() == instance.getDefinitionVersion())
                .findFirst()
                .orElseThrow(() -> new IllegalStateException(
                        "Pinned workflow definition missing: " + instance.getDefinitionName()
                                + " v" + instance.getDefinitionVersion()))
                .spec();
    }

    private void armSlaTimer(WorkflowInstance instance, WorkflowSpec.State state) {
        if (state == null || state.slaHours() <= 0) {
            return;
        }
        Instant dueAt = Instant.now().plus(state.slaHours(), ChronoUnit.HOURS);
        String severity = state.slaSeverity() != null ? state.slaSeverity() : "WARNING";
        slaTimerRepository.save(new SlaTimer(instance.getId(), state.name(), dueAt, severity));
    }

    private void cancelSlaTimers(UUID instanceId) {
        for (SlaTimer timer : slaTimerRepository.findByInstanceIdAndStatus(instanceId, "ARMED")) {
            timer.cancel();
            slaTimerRepository.save(timer);
        }
    }
}
