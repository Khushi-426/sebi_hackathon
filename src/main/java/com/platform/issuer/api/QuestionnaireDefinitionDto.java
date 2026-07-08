package com.platform.issuer.api;

import java.util.List;
import java.util.UUID;

public record QuestionnaireDefinitionDto(
        UUID id,
        String code,
        int version,
        String title,
        List<QuestionDto> questions) {
}
