package com.platform.issuer.internal;

import com.platform.issuer.api.QuestionnaireDefinitionDto;
import com.platform.issuer.api.QuestionnaireResponseDto;
import com.platform.issuer.api.QuestionnaireService;
import com.platform.issuer.api.SubmitQuestionnaireCommand;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;
import java.util.UUID;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Schema;

/** {@code /api/v1/questionnaires/**} — questionnaire definitions and responses. */
@RestController
@RequestMapping("/api/v1/questionnaires")
class QuestionnaireController {

    private final QuestionnaireService questionnaireService;

    QuestionnaireController(QuestionnaireService questionnaireService) {
        this.questionnaireService = questionnaireService;
    }

    @Operation(summary = "Get Questionnaire Definition", description = "Retrieves the latest definition of a questionnaire by code.")
    @GetMapping("/{code}")
    QuestionnaireDefinitionDto definition(@PathVariable String code) {
        return questionnaireService.latestDefinition(code)
                .orElseThrow(() -> new IllegalArgumentException("Questionnaire not found: " + code));
    }

    @Operation(summary = "Submit Questionnaire Response", description = "Submits answers for a specific questionnaire.")
    @PostMapping("/{code}/responses")
    QuestionnaireResponseDto submit(@PathVariable String code, @RequestBody @jakarta.validation.Valid SubmitRequest r) {
        return questionnaireService.submit(new SubmitQuestionnaireCommand(
                r.organizationId(), r.filingId(), r.issuerId(), code, r.submittedBy(), r.answers()));
    }

    @Operation(summary = "Get Questionnaire Responses", description = "Lists responses for a specific filing ID.")
    @GetMapping("/responses")
    java.util.List<QuestionnaireResponseDto> responses(@RequestParam UUID filingId) {
        return questionnaireService.responsesForFiling(filingId);
    }

    @Schema(description = "Request to submit a questionnaire")
    record SubmitRequest(
            @Schema(description = "Organization ID") @NotNull UUID organizationId,
            @Schema(description = "Filing ID") @NotNull UUID filingId,
            @Schema(description = "Issuer ID") @NotNull UUID issuerId,
            @Schema(description = "Submitted by User ID") UUID submittedBy,
            @Schema(description = "Key-value map of answers") @NotNull Map<String, String> answers) {
    }
}
