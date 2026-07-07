package com.platform.export.internal;

import com.platform.audit.api.AuditService;
import com.platform.export.api.ExportJobDto;
import com.platform.export.events.ExportCompleted;
import com.platform.generation.api.DraftSectionDto;
import com.platform.generation.api.GenerationService;
import com.platform.review.api.ReviewExceptionDto;
import com.platform.review.api.ReviewService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.context.ApplicationEventPublisher;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class ExportServiceTest {

    private ExportJobRepository jobRepository;
    private ExportArtifactRepository artifactRepository;
    private ReviewService reviewService;
    private GenerationService generationService;
    private AuditService auditService;
    private ApplicationEventPublisher eventPublisher;
    private ExportServiceImpl exportService;

    @BeforeEach
    void setUp() {
        jobRepository = Mockito.mock(ExportJobRepository.class);
        artifactRepository = Mockito.mock(ExportArtifactRepository.class);
        reviewService = Mockito.mock(ReviewService.class);
        generationService = Mockito.mock(GenerationService.class);
        auditService = Mockito.mock(AuditService.class);
        eventPublisher = Mockito.mock(ApplicationEventPublisher.class);

        exportService = new ExportServiceImpl(
                jobRepository, artifactRepository, reviewService,
                generationService, auditService, eventPublisher
        );
    }

    @Test
    void blocksExportWhenOpenBlockingExceptionsExist() {
        UUID orgId = UUID.randomUUID();
        UUID filingId = UUID.randomUUID();
        UUID actorId = UUID.randomUUID();

        when(jobRepository.save(any(ExportJob.class))).thenAnswer(inv -> inv.getArgument(0));
        ReviewExceptionDto ex = new ReviewExceptionDto(
                UUID.randomUUID(), orgId, filingId, "CONSISTENCY", UUID.randomUUID(),
                "BLOCKING", "Unresolved debt mismatch", "Desc", "OPEN", null, null, null
        );
        when(reviewService.findExceptionsByFiling(filingId, "OPEN")).thenReturn(List.of(ex));

        assertThatThrownBy(() -> exportService.generateFormA(orgId, filingId, actorId))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("open BLOCKING exceptions remain")
                .hasMessageContaining("Unresolved debt mismatch");
    }

    @Test
    void blocksExportWhenUnapprovedSectionsExist() {
        UUID orgId = UUID.randomUUID();
        UUID filingId = UUID.randomUUID();
        UUID actorId = UUID.randomUUID();

        when(jobRepository.save(any(ExportJob.class))).thenAnswer(inv -> inv.getArgument(0));
        when(reviewService.findExceptionsByFiling(filingId, "OPEN")).thenReturn(List.of());

        DraftSectionDto section = new DraftSectionDto(
                UUID.randomUUID(), orgId, filingId, "SEC_1", "CLASS_A", UUID.randomUUID(),
                "IN_REVIEW", "TEMPLATE", Instant.now(), Instant.now()
        );
        when(generationService.findSectionsByFiling(filingId)).thenReturn(List.of(section));

        assertThatThrownBy(() -> exportService.generateFormA(orgId, filingId, actorId))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("unapproved sections exist")
                .hasMessageContaining("SEC_1");
    }

    @Test
    void generatesFormAWhenAllGatesPass() {
        UUID orgId = UUID.randomUUID();
        UUID filingId = UUID.randomUUID();
        UUID actorId = UUID.randomUUID();

        when(jobRepository.save(any(ExportJob.class))).thenAnswer(inv -> inv.getArgument(0));
        when(artifactRepository.save(any(ExportArtifact.class))).thenAnswer(inv -> inv.getArgument(0));
        when(reviewService.findExceptionsByFiling(filingId, "OPEN")).thenReturn(List.of());

        DraftSectionDto section = new DraftSectionDto(
                UUID.randomUUID(), orgId, filingId, "SEC_1", "CLASS_A", UUID.randomUUID(),
                "APPROVED", "TEMPLATE", Instant.now(), Instant.now()
        );
        when(generationService.findSectionsByFiling(filingId)).thenReturn(List.of(section));

        ExportJobDto dto = exportService.generateFormA(orgId, filingId, actorId);

        assertThat(dto.status()).isEqualTo("COMPLETED");
        assertThat(dto.artifactS3Key()).contains("form_a");
        verify(artifactRepository).save(any(ExportArtifact.class));
        verify(eventPublisher).publishEvent(any(ExportCompleted.class));
    }
}
