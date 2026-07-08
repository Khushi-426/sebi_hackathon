package com.platform.filing.internal;

import com.platform.filing.api.CreateFilingCommand;
import com.platform.filing.api.Exchange;
import com.platform.filing.api.FilingDto;
import com.platform.filing.api.FilingService;
import com.platform.filing.api.FilingStatus;
import com.platform.filing.api.FilingStatusHistoryDto;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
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
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Schema;

/** {@code /api/v1/filings/**} — filing lifecycle. */
@RestController
@RequestMapping("/api/v1/filings")
class FilingController {

    private final FilingService filingService;

    FilingController(FilingService filingService) {
        this.filingService = filingService;
    }

    @Operation(summary = "Create Filing", description = "Creates a new filing.")
    @PostMapping
    FilingDto create(@RequestBody @jakarta.validation.Valid CreateFilingRequest r) {
        return filingService.create(new CreateFilingCommand(r.organizationId(), r.issuerId(),
                r.merchantBankerFirmId(), r.exchange(), r.projectName(), r.startDate()));
    }

    @Operation(summary = "Get Filing", description = "Retrieves a filing by ID.")
    @GetMapping("/{filingId}")
    FilingDto get(@PathVariable UUID filingId) {
        return filingService.require(filingId);
    }

    @Operation(summary = "Get Filings by Firm", description = "Lists filings for a Merchant Banker firm, optionally filtered by status.")
    @GetMapping
    List<FilingDto> byFirm(@RequestParam UUID merchantBankerFirmId,
                           @RequestParam(required = false) FilingStatus status) {
        return filingService.findByMerchantBankerFirm(merchantBankerFirmId, status);
    }

    @Operation(summary = "Transition Filing Status", description = "Transitions a filing to a new status.")
    @PostMapping("/{filingId}/transition")
    FilingDto transition(@PathVariable UUID filingId, @RequestBody @jakarta.validation.Valid TransitionRequest r) {
        return filingService.transition(filingId, r.target(), r.actorId(), r.reason());
    }

    @Operation(summary = "Get Filing Status History", description = "Retrieves the status history of a filing.")
    @GetMapping("/{filingId}/history")
    List<FilingStatusHistoryDto> history(@PathVariable UUID filingId) {
        return filingService.statusHistory(filingId);
    }

    @Schema(description = "Request to create a filing")
    record CreateFilingRequest(
            @Schema(description = "Organization ID") @NotNull UUID organizationId,
            @Schema(description = "Issuer ID") @NotNull UUID issuerId,
            @Schema(description = "Merchant Banker Firm ID") @NotNull UUID merchantBankerFirmId,
            @Schema(description = "Target Exchange") @NotNull Exchange exchange,
            @Schema(description = "Project Name") @NotBlank String projectName,
            @Schema(description = "Start Date") @NotNull LocalDate startDate) {
    }

    @Schema(description = "Request to transition a filing's status")
    record TransitionRequest(
            @Schema(description = "Target Status") @NotNull FilingStatus target,
            @Schema(description = "Actor ID triggering transition") UUID actorId,
            @Schema(description = "Reason for transition") String reason) {
    }
}
