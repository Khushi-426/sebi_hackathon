package com.platform.capitalstructure.internal;

import com.platform.auth.api.CurrentPrincipal;
import com.platform.capitalstructure.api.CapTableSnapshotDto;
import com.platform.capitalstructure.api.CapitalStructureEventDto;
import com.platform.capitalstructure.api.CapitalStructureService;
import com.platform.capitalstructure.api.RecordEventCommand;
import com.platform.capitalstructure.api.ShareholderDto;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/capital-structure")
@Tag(name = "Capital Structure API", description = "Endpoints for managing the capital structure and cap table snapshots")
public class CapitalStructureController {

    private final CapitalStructureService service;
    private final CurrentPrincipal principal;

    public CapitalStructureController(CapitalStructureService service, CurrentPrincipal principal) {
        this.service = service;
        this.principal = principal;
    }

    @PostMapping("/events")
    @Operation(summary = "Record a new capital structure event")
    public ResponseEntity<CapitalStructureEventDto> recordEvent(@RequestBody RecordEventRequest request) {
        RecordEventCommand cmd = new RecordEventCommand(
                principal.organizationId(),
                request.filingId(),
                request.eventDate(),
                request.eventType(),
                request.instrument(),
                request.quantity(),
                request.faceValue(),
                request.issuePrice(),
                request.considerationType(),
                request.allotteePartyId(),
                request.allotteeName(),
                request.sourceFactIds()
        );
        CapitalStructureEventDto dto = service.recordEvent(cmd);
        return ResponseEntity.ok(dto);
    }

    @GetMapping("/events/{filingId}")
    @Operation(summary = "Get all capital structure events for a filing")
    public ResponseEntity<List<CapitalStructureEventDto>> getEvents(@PathVariable UUID filingId) {
        return ResponseEntity.ok(service.findEventsByFiling(filingId));
    }

    @PostMapping("/shareholders")
    @Operation(summary = "Register a new shareholder")
    public ResponseEntity<ShareholderDto> registerShareholder(@RequestBody RegisterShareholderRequest request) {
        ShareholderDto dto = service.registerShareholder(
                principal.organizationId(),
                request.filingId(),
                request.name(),
                request.pan(),
                request.partyType(),
                request.directorId()
        );
        return ResponseEntity.ok(dto);
    }

    @GetMapping("/shareholders/{filingId}")
    @Operation(summary = "Get all shareholders for a filing")
    public ResponseEntity<List<ShareholderDto>> getShareholders(@PathVariable UUID filingId) {
        return ResponseEntity.ok(service.findShareholdersByFiling(filingId));
    }

    @PostMapping("/snapshots/recompute")
    @Operation(summary = "Trigger recomputation of the cap table snapshot")
    public ResponseEntity<CapTableSnapshotDto> recomputeSnapshot(
            @RequestParam UUID filingId,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate asOfDate) {
        CapTableSnapshotDto snapshot = service.recomputeCapTable(filingId, asOfDate);
        if (snapshot == null) {
            return ResponseEntity.noContent().build();
        }
        return ResponseEntity.ok(snapshot);
    }

    @GetMapping("/snapshots/{filingId}/latest")
    @Operation(summary = "Get the latest cap table snapshot for a filing")
    public ResponseEntity<CapTableSnapshotDto> getLatestSnapshot(@PathVariable UUID filingId) {
        return service.findLatestSnapshot(filingId)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    public record RecordEventRequest(
            UUID filingId,
            LocalDate eventDate,
            String eventType,
            String instrument,
            long quantity,
            java.math.BigDecimal faceValue,
            java.math.BigDecimal issuePrice,
            String considerationType,
            UUID allotteePartyId,
            String allotteeName,
            List<UUID> sourceFactIds
    ) {}

    public record RegisterShareholderRequest(
            UUID filingId,
            String name,
            String pan,
            String partyType,
            UUID directorId
    ) {}
}
