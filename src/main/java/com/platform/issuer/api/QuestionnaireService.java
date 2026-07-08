package com.platform.issuer.api;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * The questionnaire engine (§3.4). Definitions are versioned; submitted answers become
 * {@code extracted_fact} rows (via a {@code QuestionnaireAnswered} event the evidence module
 * consumes) with {@code source_channel = QUESTIONNAIRE}, so a questionnaire answer is evidence like
 * any other — traceable and confirmable.
 */
public interface QuestionnaireService {

    QuestionnaireDefinitionDto createDefinition(String code, String title, List<QuestionDto> questions);

    Optional<QuestionnaireDefinitionDto> latestDefinition(String code);

    /** Persist a response and publish {@code QuestionnaireAnswered}; returns the stored response. */
    QuestionnaireResponseDto submit(SubmitQuestionnaireCommand command);

    List<QuestionnaireResponseDto> responsesForFiling(UUID filingId);
}
