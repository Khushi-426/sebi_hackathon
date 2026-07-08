package com.platform.generation.internal;

import com.platform.auth.api.CurrentPrincipal;
import com.platform.generation.api.DraftSectionDto;
import com.platform.generation.api.EvidenceMappingDto;
import com.platform.generation.api.GenerateSectionCommand;
import com.platform.generation.api.GenerationService;
import com.platform.generation.api.SectionVersionDto;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/generation")
@Tag(name = "Generation API", description = "Endpoints for generating and retrieving deterministic draft sections (Class A and Class B)")
public class GenerationController {

    private final GenerationService generationService;
    private final CurrentPrincipal principal;

    public GenerationController(GenerationService generationService, CurrentPrincipal principal) {
        this.generationService = generationService;
        this.principal = principal;
    }

    @PostMapping("/filings/{filingId}/sections/{sectionCode}/generate-class-a")
    @Operation(summary = "Generate a Class A section via deterministic template substitution")
    public ResponseEntity<DraftSectionDto> generateClassA(
            @PathVariable UUID filingId,
            @PathVariable String sectionCode) {
        GenerateSectionCommand cmd = new GenerateSectionCommand(
                principal.organizationId(),
                filingId,
                sectionCode,
                principal.userId().toString()
        );
        return ResponseEntity.ok(generationService.generateClassA(cmd));
    }

    @PostMapping("/filings/{filingId}/sections/{sectionCode}/generate-class-b")
    @Operation(summary = "Generate a Class B section (structured table + verified narrative)")
    public ResponseEntity<DraftSectionDto> generateClassB(
            @PathVariable UUID filingId,
            @PathVariable String sectionCode) {
        GenerateSectionCommand cmd = new GenerateSectionCommand(
                principal.organizationId(),
                filingId,
                sectionCode,
                principal.userId().toString()
        );
        return ResponseEntity.ok(generationService.generateClassB(cmd));
    }

    @GetMapping("/filings/{filingId}/sections")
    @Operation(summary = "List all draft sections for a filing")
    public ResponseEntity<List<DraftSectionDto>> findSectionsByFiling(@PathVariable UUID filingId) {
        return ResponseEntity.ok(generationService.findSectionsByFiling(filingId));
    }

    @GetMapping("/filings/{filingId}/sections/{sectionCode}")
    @Operation(summary = "Get a specific draft section for a filing")
    public ResponseEntity<DraftSectionDto> findSectionByFilingAndCode(
            @PathVariable UUID filingId,
            @PathVariable String sectionCode) {
        return generationService.findSectionByFilingAndCode(filingId, sectionCode)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/sections/{draftSectionId}/versions")
    @Operation(summary = "Get the version history of a draft section")
    public ResponseEntity<List<SectionVersionDto>> findVersionHistory(@PathVariable UUID draftSectionId) {
        return ResponseEntity.ok(generationService.findVersionHistory(draftSectionId));
    }

    @GetMapping("/versions/{versionId}/evidence")
    @Operation(summary = "Get the evidence mapping for a specific section version")
    public ResponseEntity<List<EvidenceMappingDto>> findEvidenceMappingByVersion(@PathVariable UUID versionId) {
        return ResponseEntity.ok(generationService.findEvidenceMappingByVersion(versionId));
    }

    @PatchMapping("/sections/{draftSectionId}/review-status")
    @Operation(summary = "Update the review status of a draft section")
    public ResponseEntity<Void> updateReviewStatus(
            @PathVariable UUID draftSectionId,
            @RequestBody UpdateReviewStatusRequest request) {
        generationService.updateSectionReviewStatus(draftSectionId, request.reviewStatus());
        return ResponseEntity.noContent().build();
    }
}
