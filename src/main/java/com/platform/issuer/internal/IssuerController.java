package com.platform.issuer.internal;

import com.platform.issuer.api.CreateIssuerCommand;
import com.platform.issuer.api.IssuerDto;
import com.platform.issuer.api.IssuerService;
import com.platform.issuer.api.PartyDto;
import com.platform.issuer.api.PartyType;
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

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

/** {@code /api/v1/issuers/**} — issuer master and party registries. */
@RestController
@RequestMapping("/api/v1/issuers")
class IssuerController {

    private final IssuerService issuerService;

    IssuerController(IssuerService issuerService) {
        this.issuerService = issuerService;
    }

    @PostMapping
    IssuerDto create(@RequestBody @jakarta.validation.Valid CreateIssuerRequest r) {
        return issuerService.create(new CreateIssuerCommand(r.organizationId(), r.cin(), r.pan(),
                r.gstin(), r.legalName(), r.nicCode(), r.incorporationDate(), r.registeredOffice()));
    }

    @GetMapping("/{issuerId}")
    IssuerDto get(@PathVariable UUID issuerId) {
        return issuerService.require(issuerId);
    }

    @PostMapping("/{issuerId}/parties")
    PartyDto addParty(@PathVariable UUID issuerId, @RequestBody @jakarta.validation.Valid PartyRequest r) {
        return issuerService.addParty(issuerId, r.partyType(), r.name(), r.identifier(), r.role());
    }

    @GetMapping("/{issuerId}/parties")
    List<PartyDto> parties(@PathVariable UUID issuerId, @RequestParam(required = false) PartyType partyType) {
        return issuerService.parties(issuerId, partyType);
    }

    @ExceptionHandler(IllegalArgumentException.class)
    ResponseEntity<String> onBadInput(IllegalArgumentException e) {
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(e.getMessage());
    }

    record CreateIssuerRequest(
            @NotNull UUID organizationId,
            @NotBlank String cin,
            String pan,
            String gstin,
            @NotBlank String legalName,
            String nicCode,
            LocalDate incorporationDate,
            String registeredOffice) {
    }

    record PartyRequest(
            @NotNull PartyType partyType,
            @NotBlank String name,
            String identifier,
            String role) {
    }
}
