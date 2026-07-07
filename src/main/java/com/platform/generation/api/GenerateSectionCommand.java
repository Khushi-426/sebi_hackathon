package com.platform.generation.api;

import java.util.UUID;

public record GenerateSectionCommand(
        UUID organizationId,
        UUID filingId,
        String sectionCode,
        String actorId
) {}
