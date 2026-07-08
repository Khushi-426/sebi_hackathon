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

/** {@code /api/v1/filings/**} — filing lifecycle. */
@RestController
@RequestMapping("/api/v1/filings")
class FilingController {

    private final FilingService filingService;

    FilingController(FilingService filingService) {
        this.filingService = filingService;
    }

    @PostMapping
    FilingDto create(@RequestBody @jakarta.validation.Valid CreateFilingRequest r) {
        return filingService.create(new CreateFilingCommand(r.organizationId(), r.issuerId(),
                r.merchantBankerFirmId(), r.exchange(), r.projectName(), r.startDate()));
    }

    @GetMapping("/{filingId}")
    FilingDto get(@PathVariable UUID filingId) {
        return filingService.require(filingId);
    }

    @GetMapping
    List<FilingDto> byFirm(@RequestParam UUID merchantBankerFirmId,
                           @RequestParam(required = false) FilingStatus status) {
        return filingService.findByMerchantBankerFirm(merchantBankerFirmId, status);
    }

    @PostMapping("/{filingId}/transition")
    FilingDto transition(@PathVariable UUID filingId, @RequestBody @jakarta.validation.Valid TransitionRequest r) {
        return filingService.transition(filingId, r.target(), r.actorId(), r.reason());
    }

    @GetMapping("/{filingId}/history")
    List<FilingStatusHistoryDto> history(@PathVariable UUID filingId) {
        return filingService.statusHistory(filingId);
    }

    record CreateFilingRequest(
            @NotNull UUID organizationId,
            @NotNull UUID issuerId,
            @NotNull UUID merchantBankerFirmId,
            @NotNull Exchange exchange,
            @NotBlank String projectName,
            @NotNull LocalDate startDate) {
    }

    record TransitionRequest(@NotNull FilingStatus target, UUID actorId, String reason) {
    }
}
