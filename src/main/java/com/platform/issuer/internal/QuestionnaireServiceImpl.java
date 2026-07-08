package com.platform.issuer.internal;

import com.platform.audit.api.AuditEntry;
import com.platform.audit.api.AuditService;
import com.platform.issuer.api.QuestionDto;
import com.platform.issuer.api.QuestionnaireDefinitionDto;
import com.platform.issuer.api.QuestionnaireResponseDto;
import com.platform.issuer.api.QuestionnaireService;
import com.platform.issuer.api.SubmitQuestionnaireCommand;
import com.platform.issuer.events.QuestionnaireAnswered;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@Transactional
class QuestionnaireServiceImpl implements QuestionnaireService {

    private final QuestionnaireDefinitionRepository definitionRepository;
    private final QuestionnaireResponseRepository responseRepository;
    private final AuditService auditService;
    private final ApplicationEventPublisher eventPublisher;

    QuestionnaireServiceImpl(QuestionnaireDefinitionRepository definitionRepository,
                             QuestionnaireResponseRepository responseRepository,
                             AuditService auditService,
                             ApplicationEventPublisher eventPublisher) {
        this.definitionRepository = definitionRepository;
        this.responseRepository = responseRepository;
        this.auditService = auditService;
        this.eventPublisher = eventPublisher;
    }

    @Override
    public QuestionnaireDefinitionDto createDefinition(String code, String title, List<QuestionDto> questions) {
        int nextVersion = definitionRepository.findFirstByCodeOrderByDefinitionVersionDesc(code)
                .map(QuestionnaireDefinition::getDefinitionVersion).orElse(0) + 1;
        QuestionnaireDefinition definition = new QuestionnaireDefinition(code, nextVersion, title, questions);
        definition = definitionRepository.save(definition);
        auditService.record(AuditEntry.created("QUESTIONNAIRE_DEFINITION", definition.getId(),
                code + " v" + nextVersion));
        return definition.toDto();
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<QuestionnaireDefinitionDto> latestDefinition(String code) {
        return definitionRepository.findFirstByCodeOrderByDefinitionVersionDesc(code)
                .map(QuestionnaireDefinition::toDto);
    }

    @Override
    public QuestionnaireResponseDto submit(SubmitQuestionnaireCommand command) {
        QuestionnaireDefinition definition = definitionRepository
                .findFirstByCodeOrderByDefinitionVersionDesc(command.definitionCode())
                .orElseThrow(() -> new IllegalArgumentException(
                        "No questionnaire definition: " + command.definitionCode()));

        QuestionnaireResponse response = new QuestionnaireResponse(command.organizationId(),
                command.filingId(), command.issuerId(), command.definitionCode(),
                command.answers(), command.submittedBy());
        response = responseRepository.save(response);

        // Resolve each answered question to a materializable fact position (§3.4).
        List<QuestionnaireAnswered.AnsweredFact> facts = new ArrayList<>();
        for (QuestionDto q : definition.questions()) {
            String value = command.answers() == null ? null : command.answers().get(q.code());
            if (value != null && !value.isBlank()) {
                facts.add(new QuestionnaireAnswered.AnsweredFact(
                        q.entityType(), q.entityRef(), q.fieldName(), q.dataType(), value));
            }
        }

        auditService.record(AuditEntry.created("QUESTIONNAIRE_RESPONSE", response.getId(),
                command.definitionCode() + " (" + facts.size() + " answers)"));
        eventPublisher.publishEvent(new QuestionnaireAnswered(response.getId(), command.organizationId(),
                command.filingId(), command.issuerId(), command.definitionCode(), facts));

        return response.toDto();
    }

    @Override
    @Transactional(readOnly = true)
    public List<QuestionnaireResponseDto> responsesForFiling(UUID filingId) {
        return responseRepository.findByFilingIdOrderByCreatedAtDesc(filingId).stream()
                .map(QuestionnaireResponse::toDto).collect(Collectors.toList());
    }
}
