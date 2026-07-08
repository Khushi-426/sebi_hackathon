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

/** {@code /api/v1/merchant-bankers/**} — MB firm registry and mandates. */
@RestController
@RequestMapping("/api/v1/merchant-bankers")
class MerchantBankerController {

    private final MerchantBankerService service;

    MerchantBankerController(MerchantBankerService service) {
        this.service = service;
    }

    @PostMapping("/firms")
    MerchantBankerFirmDto register(@RequestBody @jakarta.validation.Valid RegisterFirmRequest r) {
        return service.registerFirm(r.organizationId(), r.firmName(), r.sebiRegistrationNo(), r.registrationValidTo());
    }

    @GetMapping("/firms/{firmId}")
    MerchantBankerFirmDto get(@PathVariable UUID firmId) {
        return service.requireFirm(firmId);
    }

    @PostMapping("/firms/{firmId}/mandates")
    MandateDto createMandate(@PathVariable UUID firmId, @RequestBody @jakarta.validation.Valid MandateRequest r) {
        return service.createMandate(firmId, r.issuerId(), r.filingId(), r.role());
    }

    @GetMapping("/firms/{firmId}/mandates")
    List<MandateDto> mandates(@PathVariable UUID firmId) {
        return service.mandatesForFirm(firmId);
    }

    record RegisterFirmRequest(
            @NotNull UUID organizationId,
            @NotBlank String firmName,
            @NotBlank String sebiRegistrationNo,
            LocalDate registrationValidTo) {
    }

    record MandateRequest(
            @NotNull UUID issuerId,
            UUID filingId,
            @NotBlank String role) {
    }
}
