package com.platform.audit.internal;

import com.platform.audit.api.AuditLogDto;
import com.platform.audit.api.AuditService;
import com.platform.audit.api.AuditAction;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class AuditControllerIntegrationTest {

    private MockMvc mockMvc;
    private AuditService auditService;

    @BeforeEach
    void setUp() {
        auditService = mock(AuditService.class);
        mockMvc = MockMvcBuilders.standaloneSetup(new AuditController(auditService)).build();
    }

    @Test
    void getAuditLogs() throws Exception {
        UUID orgId = UUID.randomUUID();
        AuditLogDto dto = new AuditLogDto(
                UUID.randomUUID(), 1L, Instant.now(), AuditAction.CREATE,
                "USER", UUID.randomUUID(), orgId,
                "FILING", UUID.randomUUID(), "Test reason", "hash123"
        );
        when(auditService.getLogsByOrganization(orgId)).thenReturn(List.of(dto));

        mockMvc.perform(get("/api/v1/audit").param("organizationId", orgId.toString()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].action").value("CREATE"))
                .andExpect(jsonPath("$[0].rowHash").value("hash123"));
    }

    @Test
    void verifyChain() throws Exception {
        AuditService.ChainVerification verification = new AuditService.ChainVerification(true, 10L, -1L);
        when(auditService.verifyChain()).thenReturn(verification);

        mockMvc.perform(get("/api/v1/audit/verify"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.intact").value(true))
                .andExpect(jsonPath("$.rowsChecked").value(10))
                .andExpect(jsonPath("$.firstBrokenSeq").value(-1));
    }
}
