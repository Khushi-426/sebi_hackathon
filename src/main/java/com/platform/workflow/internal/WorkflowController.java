package com.platform.workflow.internal;

import com.platform.workflow.api.ActorContext;
import com.platform.workflow.api.WorkflowDefinitionDto;
import com.platform.workflow.api.WorkflowInstanceDto;
import com.platform.workflow.api.WorkflowService;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Set;
import java.util.UUID;

/** {@code /api/v1/workflows/**} — workflow instances and transitions. */
@RestController
@RequestMapping("/api/v1/workflows")
class WorkflowController {

    private final WorkflowService workflowService;

    WorkflowController(WorkflowService workflowService) {
        this.workflowService = workflowService;
    }

    @PostMapping("/instances")
    WorkflowInstanceDto start(@RequestBody @jakarta.validation.Valid StartRequest r) {
        return workflowService.start(r.definitionName(), r.organizationId(), r.filingId(), r.subjectRef());
    }

    @PostMapping("/instances/{instanceId}/fire")
    WorkflowInstanceDto fire(@PathVariable UUID instanceId, @RequestBody @jakarta.validation.Valid FireRequest r) {
        return workflowService.fire(instanceId, r.event(),
                new ActorContext(r.actorId(), r.role(), r.credentials() == null ? Set.of() : r.credentials()));
    }

    @GetMapping("/instances/{instanceId}")
    WorkflowInstanceDto get(@PathVariable UUID instanceId) {
        return workflowService.find(instanceId)
                .orElseThrow(() -> new IllegalArgumentException("Instance not found: " + instanceId));
    }

    @GetMapping("/instances")
    List<WorkflowInstanceDto> byFiling(@RequestParam UUID filingId) {
        return workflowService.findByFiling(filingId);
    }

    @GetMapping("/definitions/{name}")
    WorkflowDefinitionDto definition(@PathVariable String name) {
        return workflowService.definition(name)
                .orElseThrow(() -> new IllegalArgumentException("Definition not found: " + name));
    }

    @ExceptionHandler(IllegalStateException.class)
    ResponseEntity<String> onIllegalState(IllegalStateException e) {
        return ResponseEntity.status(HttpStatus.CONFLICT).body(e.getMessage());
    }

    @ExceptionHandler(IllegalArgumentException.class)
    ResponseEntity<String> onBadInput(IllegalArgumentException e) {
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(e.getMessage());
    }

    record StartRequest(
            @NotBlank String definitionName,
            @NotNull UUID organizationId,
            @NotNull UUID filingId,
            String subjectRef) {
    }

    record FireRequest(
            @NotBlank String event,
            @NotNull UUID actorId,
            @NotBlank String role,
            Set<String> credentials) {
    }
}
