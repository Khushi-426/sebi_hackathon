package com.platform.audit.internal;

import com.platform.audit.api.AuditLogDto;
import com.platform.audit.api.AuditService;
import io.swagger.v3.oas.annotations.Operation;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/audit")
class AuditController {

    private final AuditService auditService;

    AuditController(AuditService auditService) {
        this.auditService = auditService;
    }

    @Operation(summary = "List Audit Logs", description = "Lists audit log entries for a given organization.")
    @GetMapping
    List<AuditLogDto> getAuditLogs(@RequestParam UUID organizationId) {
        return auditService.getLogsByOrganization(organizationId);
    }

    @Operation(summary = "Verify Hash Chain", description = "Walks the entire audit log hash chain to confirm cryptographic integrity.")
    @GetMapping("/verify")
    AuditService.ChainVerification verifyChain() {
        return auditService.verifyChain();
    }
}
