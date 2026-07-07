package com.platform.generation.api;

import java.time.Instant;
import java.util.UUID;

public record SectionTemplateDto(
        UUID id,
        String sectionCode,
        String sectionClass,
        String templateName,
        String templateContent,
        boolean active,
        Instant createdAt,
        Instant updatedAt
) {}
