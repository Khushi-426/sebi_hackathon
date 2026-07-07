package com.platform.verification.internal;

import com.platform.generation.events.SectionGenerated;
import com.platform.verification.api.VerificationService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
class SectionGenerationListener {

    private static final Logger log = LoggerFactory.getLogger(SectionGenerationListener.class);

    private final VerificationService verificationService;

    SectionGenerationListener(VerificationService verificationService) {
        this.verificationService = verificationService;
    }

    @EventListener
    @Transactional
    public void onSectionGenerated(SectionGenerated event) {
        log.info("SectionGenerated event received for version {}. Triggering automated G4 verification gate.", event.sectionVersionId());
        if (event.sectionVersionId() != null && event.organizationId() != null) {
            verificationService.verifySectionVersion(event.organizationId(), event.sectionVersionId());
        }
    }
}
