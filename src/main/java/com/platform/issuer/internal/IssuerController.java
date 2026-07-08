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
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Schema;

/** {@code /api/v1/issuers/**} — issuer master and party registries. */
@RestController
@RequestMapping("/api/v1/issuers")
class IssuerController {

    private final IssuerService issuerService;

    IssuerController(IssuerService issuerService) {
        this.issuerService = issuerService;
    }

    @Operation(summary = "Create Issuer", description = "Creates a new issuer profile.")
    @PostMapping
    IssuerDto create(@RequestBody @jakarta.validation.Valid CreateIssuerRequest r) {
        return issuerService.create(new CreateIssuerCommand(r.organizationId(), r.cin(), r.pan(),
                r.gstin(), r.legalName(), r.nicCode(), r.incorporationDate(), r.registeredOffice()));
    }

    @Operation(summary = "Get Issuer", description = "Retrieves an issuer profile by ID.")
    @GetMapping("/{issuerId}")
    IssuerDto get(@PathVariable UUID issuerId) {
        return issuerService.require(issuerId);
    }

    @Operation(summary = "Add Party", description = "Adds a party (e.g., Director, Promoter) to an issuer.")
    @PostMapping("/{issuerId}/parties")
    PartyDto addParty(@PathVariable UUID issuerId, @RequestBody @jakarta.validation.Valid PartyRequest r) {
        return issuerService.addParty(issuerId, r.partyType(), r.name(), r.identifier(), r.role());
    }

    @Operation(summary = "Get Parties", description = "Lists parties associated with an issuer, optionally filtered by type.")
    @GetMapping("/{issuerId}/parties")
    List<PartyDto> parties(@PathVariable UUID issuerId, @RequestParam(required = false) PartyType partyType) {
        return issuerService.parties(issuerId, partyType);
    }

    @ExceptionHandler(IllegalArgumentException.class)
    ResponseEntity<String> onBadInput(IllegalArgumentException e) {
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(e.getMessage());
    }

    @Schema(description = "Request to create an issuer")
    record CreateIssuerRequest(
            @Schema(description = "Organization ID") @NotNull UUID organizationId,
            @Schema(description = "Corporate Identification Number") @NotBlank String cin,
            @Schema(description = "Permanent Account Number") String pan,
            @Schema(description = "GST Identification Number") String gstin,
            @Schema(description = "Legal Name") @NotBlank String legalName,
            @Schema(description = "NIC Code") String nicCode,
            @Schema(description = "Date of Incorporation") LocalDate incorporationDate,
            @Schema(description = "Registered Office Address") String registeredOffice) {
    }

    @Schema(description = "Request to add a party to an issuer")
    record PartyRequest(
            @Schema(description = "Type of party") @NotNull PartyType partyType,
            @Schema(description = "Name of the party") @NotBlank String name,
            @Schema(description = "Identifier (e.g., DIN/PAN)") String identifier,
            @Schema(description = "Role description") String role) {
    }
}
