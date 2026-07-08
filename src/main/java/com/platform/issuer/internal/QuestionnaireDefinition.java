package com.platform.issuer.internal;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.platform.issuer.api.QuestionDto;
import com.platform.issuer.api.QuestionnaireDefinitionDto;
import com.platform.shared.domain.BaseEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;

import java.util.Collections;
import java.util.List;

/** A versioned questionnaire definition (§3.4). Questions live in {@code questions_json}. */
@Entity
@Table(name = "questionnaire_definition")
public class QuestionnaireDefinition extends BaseEntity {

    private static final ObjectMapper MAPPER = new ObjectMapper();

    @Column(name = "code", nullable = false, length = 64)
    private String code;

    @Column(name = "definition_version", nullable = false)
    private int definitionVersion;

    @Column(name = "title", nullable = false, length = 256)
    private String title;

    @Column(name = "questions_json", nullable = false, columnDefinition = "jsonb")
    private String questionsJson;

    protected QuestionnaireDefinition() {}

    public QuestionnaireDefinition(String code, int definitionVersion, String title, List<QuestionDto> questions) {
        this.code = code;
        this.definitionVersion = definitionVersion;
        this.title = title;
        this.questionsJson = serialize(questions);
    }

    List<QuestionDto> questions() {
        try {
            return MAPPER.readValue(questionsJson, new TypeReference<List<QuestionDto>>() {});
        } catch (Exception e) {
            return Collections.emptyList();
        }
    }

    private static String serialize(List<QuestionDto> questions) {
        try {
            return MAPPER.writeValueAsString(questions != null ? questions : Collections.emptyList());
        } catch (Exception e) {
            return "[]";
        }
    }

    QuestionnaireDefinitionDto toDto() {
        return new QuestionnaireDefinitionDto(getId(), code, definitionVersion, title, questions());
    }

    String getCode() { return code; }
    int getDefinitionVersion() { return definitionVersion; }
}
