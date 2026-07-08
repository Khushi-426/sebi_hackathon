package com.platform.merchantbanker.internal;

import com.platform.merchantbanker.api.MandateDto;
import com.platform.merchantbanker.api.MerchantBankerFirmDto;
import com.platform.merchantbanker.api.MerchantBankerService;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Schema;

/** {@code /api/v1/merchant-bankers/**} — MB firm registry and mandates. */
@RestController
@RequestMapping("/api/v1/merchant-bankers")
class MerchantBankerController {

    private final MerchantBankerService service;

    MerchantBankerController(MerchantBankerService service) {
        this.service = service;
    }

    @Operation(summary = "Register Firm", description = "Registers a new Merchant Banker firm.")
    @PostMapping("/firms")
    MerchantBankerFirmDto register(@RequestBody @jakarta.validation.Valid RegisterFirmRequest r) {
        return service.registerFirm(r.organizationId(), r.firmName(), r.sebiRegistrationNo(), r.registrationValidTo());
    }

    @Operation(summary = "Get Firm", description = "Retrieves a Merchant Banker firm by ID.")
    @GetMapping("/firms/{firmId}")
    MerchantBankerFirmDto get(@PathVariable UUID firmId) {
        return service.requireFirm(firmId);
    }

    @Operation(summary = "Create Mandate", description = "Creates a new mandate for a firm.")
    @PostMapping("/firms/{firmId}/mandates")
    MandateDto createMandate(@PathVariable UUID firmId, @RequestBody @jakarta.validation.Valid MandateRequest r) {
        return service.createMandate(firmId, r.issuerId(), r.filingId(), r.role());
    }

    @Operation(summary = "Get Mandates", description = "Lists mandates for a specific firm.")
    @GetMapping("/firms/{firmId}/mandates")
    List<MandateDto> mandates(@PathVariable UUID firmId) {
        return service.mandatesForFirm(firmId);
    }

    @Schema(description = "Request to register a Merchant Banker firm")
    record RegisterFirmRequest(
            @Schema(description = "Organization ID") @NotNull UUID organizationId,
            @Schema(description = "Firm Name") @NotBlank String firmName,
            @Schema(description = "SEBI Registration Number") @NotBlank String sebiRegistrationNo,
            @Schema(description = "Registration Valid To Date") LocalDate registrationValidTo) {
    }

    @Schema(description = "Request to create a mandate")
    record MandateRequest(
            @Schema(description = "Issuer ID") @NotNull UUID issuerId,
            @Schema(description = "Filing ID") UUID filingId,
            @Schema(description = "Role in the mandate") @NotBlank String role) {
    }
}
