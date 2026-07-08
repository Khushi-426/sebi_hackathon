package com.platform.aiintegration.internal;

import com.platform.aiintegration.api.AiJobService;
import com.platform.aiintegration.api.AiJobService.AiJobDto;
import io.swagger.v3.oas.annotations.Operation;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/jobs")
class AiJobController {

    private final AiJobService aiJobService;

    AiJobController(AiJobService aiJobService) {
        this.aiJobService = aiJobService;
    }

    @Operation(summary = "Poll for Pending Jobs", description = "Endpoint for the Python worker to pull pending extraction jobs.")
    @GetMapping("/pending")
    List<AiJobDto> getPendingJobs() {
        return aiJobService.getPendingJobs();
    }

    @Operation(summary = "Submit Job Results", description = "Endpoint for the Python worker to push extracted facts back.")
    @PostMapping("/{id}/results")
    ResponseEntity<Void> submitResults(@PathVariable("id") UUID jobId, @RequestBody AiJobResultRequest request) {
        aiJobService.handleResult(
                jobId,
                request.resultPayload(),
                request.modelName(),
                request.modelVersion(),
                request.inputTokens(),
                request.outputTokens(),
                request.latencyMs(),
                request.costMicrocents()
        );
        return ResponseEntity.ok().build();
    }
}
