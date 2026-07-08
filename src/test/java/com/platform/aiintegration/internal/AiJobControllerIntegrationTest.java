package com.platform.aiintegration.internal;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.platform.aiintegration.api.AiJobService;
import com.platform.aiintegration.api.AiJobService.AiJobDto;
import com.platform.aiintegration.api.AiJobService.JobType;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class AiJobControllerIntegrationTest {

    private MockMvc mockMvc;
    private AiJobService aiJobService;
    private ObjectMapper objectMapper;

    @BeforeEach
    void setUp() {
        aiJobService = mock(AiJobService.class);
        objectMapper = new ObjectMapper();
        mockMvc = MockMvcBuilders.standaloneSetup(new AiJobController(aiJobService)).build();
    }

    @Test
    void getPendingJobs() throws Exception {
        AiJobDto dto = new AiJobDto(
                UUID.randomUUID(), UUID.randomUUID(), UUID.randomUUID(),
                JobType.EXTRACT, UUID.randomUUID(), UUID.randomUUID(),
                "DISPATCHED", Instant.now(), null, null, 0, null
        );

        when(aiJobService.getPendingJobs()).thenReturn(List.of(dto));

        mockMvc.perform(get("/api/v1/jobs/pending"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].status").value("DISPATCHED"))
                .andExpect(jsonPath("$[0].jobType").value("EXTRACT"));
    }

    @Test
    void submitResults() throws Exception {
        UUID jobId = UUID.randomUUID();
        AiJobResultRequest request = new AiJobResultRequest(
                "{\"key\":\"value\"}", "gemini-pro", "v1", 100, 50, 200, 10L
        );

        mockMvc.perform(post("/api/v1/jobs/{id}/results", jobId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk());

        verify(aiJobService).handleResult(
                eq(jobId), eq("{\"key\":\"value\"}"), eq("gemini-pro"), eq("v1"),
                eq(100), eq(50), eq(200), eq(10L)
        );
    }
}
