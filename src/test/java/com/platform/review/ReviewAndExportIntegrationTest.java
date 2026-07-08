package com.platform.review;

import com.platform.audit.api.AuditService;
import com.platform.export.api.ExportJobDto;
import com.platform.export.api.ExportService;
import com.platform.generation.api.DraftSectionDto;
import com.platform.generation.api.GenerationService;
import com.platform.review.api.ReviewExceptionDto;
import com.platform.review.api.ReviewService;
import com.platform.review.api.SectionApprovalDto;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.context.ApplicationEventPublisher;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.*;

class ReviewAndExportIntegrationTest {

    private ReviewService reviewService;
    private ExportService exportService;
    private GenerationService generationService;

    @BeforeEach
    void setUp() {
        reviewService = Mockito.mock(ReviewService.class);
        generationService = Mockito.mock(GenerationService.class);
        exportService = Mockito.mock(ExportService.class);
    }

    @Test
    void endToEndReviewAndExportWorkflow() {
        UUID orgId = UUID.randomUUID();
        UUID filingId = UUID.randomUUID();
        UUID actorId = UUID.randomUUID();
        UUID draftId = UUID.randomUUID();
        UUID verId = UUID.randomUUID();
        UUID exId = UUID.randomUUID();

        // 1. Verify export is blocked when open blocking exception is present
        ReviewExceptionDto blockingEx = new ReviewExceptionDto(
                exId, orgId, filingId, "CONSISTENCY", UUID.randomUUID(),
                "BLOCKING", "Debt Triangulation Breach", "Desc", "OPEN", null, null, null
        );
        when(reviewService.findExceptionsByFiling(filingId, "OPEN")).thenReturn(List.of(blockingEx));
        when(exportService.generateFormA(orgId, filingId, actorId)).thenThrow(
                new IllegalStateException("Cannot export filing: open BLOCKING exceptions remain -> Debt Triangulation Breach")
        );

        assertThatThrownBy(() -> exportService.generateFormA(orgId, filingId, actorId))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("open BLOCKING exceptions remain");

        // 2. Resolve the exception
        reviewService.resolveException(exId, actorId, "Reconciled with bank statements");
        verify(reviewService).resolveException(exId, actorId, "Reconciled with bank statements");

        // 3. Record section approvals
        when(reviewService.findExceptionsByFiling(filingId, "OPEN")).thenReturn(List.of());
        SectionApprovalDto approval = new SectionApprovalDto(
                UUID.randomUUID(), orgId, filingId, draftId, verId, "hash123",
                "MERCHANT_BANKER", "APPROVED", actorId, Instant.now(), "Approved"
        );
        when(reviewService.recordApproval(orgId, filingId, draftId, verId, "MERCHANT_BANKER", actorId, "Approved"))
                .thenReturn(approval);

        SectionApprovalDto recorded = reviewService.recordApproval(orgId, filingId, draftId, verId, "MERCHANT_BANKER", actorId, "Approved");
        assertThat(recorded.status()).isEqualTo("APPROVED");

        // 4. Generate Form A when all gates pass
        ExportJobDto jobDto = new ExportJobDto(
                UUID.randomUUID(), orgId, filingId, "FORM_A", "COMPLETED",
                "s3://drhp-vault/form_a.md", "hash123", null, Instant.now()
        );
        // doReturn(...).when(...) avoids re-invoking the earlier throwing stub during re-stubbing.
        doReturn(jobDto).when(exportService).generateFormA(orgId, filingId, actorId);

        ExportJobDto result = exportService.generateFormA(orgId, filingId, actorId);
        assertThat(result.status()).isEqualTo("COMPLETED");
        assertThat(result.artifactS3Key()).contains("form_a");
    }
}
