package com.platform.generation.internal;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.platform.auth.api.CurrentPrincipal;
import com.platform.generation.api.DraftSectionDto;
import com.platform.generation.api.EvidenceMappingDto;
import com.platform.generation.api.GenerateSectionCommand;
import com.platform.generation.api.GenerationService;
import com.platform.generation.api.SectionVersionDto;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class GenerationControllerIntegrationTest {

    private MockMvc mockMvc;
    private GenerationService generationService;
    private CurrentPrincipal principal;
    private final ObjectMapper mapper = new ObjectMapper();

    @BeforeEach
    void setUp() {
        generationService = mock(GenerationService.class);
        principal = new CurrentPrincipal(UUID.randomUUID(), UUID.randomUUID(), "test@example.com", UUID.randomUUID(), Set.of());
        GenerationController controller = new GenerationController(generationService, principal);
        mockMvc = MockMvcBuilders.standaloneSetup(controller).build();
    }

    @Test
    void generateClassA() throws Exception {
        UUID filingId = UUID.randomUUID();
        DraftSectionDto response = new DraftSectionDto(UUID.randomUUID(), UUID.randomUUID(), filingId, "RISK_FACTORS", "CLASS_A", UUID.randomUUID(), "IN_REVIEW", "TEMPLATE_SUBSTITUTION", Instant.now(), Instant.now());
        when(generationService.generateClassA(any(GenerateSectionCommand.class))).thenReturn(response);

        mockMvc.perform(post("/api/v1/generation/filings/{filingId}/sections/RISK_FACTORS/generate-class-a", filingId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(response.id().toString()))
                .andExpect(jsonPath("$.sectionCode").value("RISK_FACTORS"));
    }

    @Test
    void generateClassB() throws Exception {
        UUID filingId = UUID.randomUUID();
        DraftSectionDto response = new DraftSectionDto(UUID.randomUUID(), UUID.randomUUID(), filingId, "CAPITAL_STRUCTURE", "CLASS_B", UUID.randomUUID(), "IN_REVIEW", "TABLE_AND_NARRATIVE", Instant.now(), Instant.now());
        when(generationService.generateClassB(any(GenerateSectionCommand.class))).thenReturn(response);

        mockMvc.perform(post("/api/v1/generation/filings/{filingId}/sections/CAPITAL_STRUCTURE/generate-class-b", filingId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(response.id().toString()))
                .andExpect(jsonPath("$.sectionCode").value("CAPITAL_STRUCTURE"));
    }

    @Test
    void findSectionsByFiling() throws Exception {
        UUID filingId = UUID.randomUUID();
        when(generationService.findSectionsByFiling(filingId)).thenReturn(List.of());

        mockMvc.perform(get("/api/v1/generation/filings/{filingId}/sections", filingId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray());
    }

    @Test
    void findSectionByFilingAndCode_found() throws Exception {
        UUID filingId = UUID.randomUUID();
        DraftSectionDto response = new DraftSectionDto(UUID.randomUUID(), UUID.randomUUID(), filingId, "RISK_FACTORS", "CLASS_A", UUID.randomUUID(), "IN_REVIEW", "TEMPLATE_SUBSTITUTION", Instant.now(), Instant.now());
        when(generationService.findSectionByFilingAndCode(filingId, "RISK_FACTORS")).thenReturn(Optional.of(response));

        mockMvc.perform(get("/api/v1/generation/filings/{filingId}/sections/RISK_FACTORS", filingId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.sectionCode").value("RISK_FACTORS"));
    }

    @Test
    void findSectionByFilingAndCode_notFound() throws Exception {
        UUID filingId = UUID.randomUUID();
        when(generationService.findSectionByFilingAndCode(filingId, "UNKNOWN")).thenReturn(Optional.empty());

        mockMvc.perform(get("/api/v1/generation/filings/{filingId}/sections/UNKNOWN", filingId))
                .andExpect(status().isNotFound());
    }

    @Test
    void findVersionHistory() throws Exception {
        UUID sectionId = UUID.randomUUID();
        when(generationService.findVersionHistory(sectionId)).thenReturn(List.of());

        mockMvc.perform(get("/api/v1/generation/sections/{sectionId}/versions", sectionId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray());
    }

    @Test
    void findEvidenceMappingByVersion() throws Exception {
        UUID versionId = UUID.randomUUID();
        when(generationService.findEvidenceMappingByVersion(versionId)).thenReturn(List.of());

        mockMvc.perform(get("/api/v1/generation/versions/{versionId}/evidence", versionId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray());
    }

    @Test
    void updateReviewStatus() throws Exception {
        UUID sectionId = UUID.randomUUID();
        UpdateReviewStatusRequest req = new UpdateReviewStatusRequest("APPROVED");

        mockMvc.perform(patch("/api/v1/generation/sections/{sectionId}/review-status", sectionId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(mapper.writeValueAsString(req)))
                .andExpect(status().isNoContent());

        verify(generationService).updateSectionReviewStatus(eq(sectionId), eq("APPROVED"));
    }
}
