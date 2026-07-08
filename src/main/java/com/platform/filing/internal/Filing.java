package com.platform.filing.internal;

import com.platform.filing.api.Exchange;
import com.platform.filing.api.FilingDto;
import com.platform.filing.api.FilingStatus;
import com.platform.shared.domain.TenantScopedEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Table;

import java.time.LocalDate;
import java.util.UUID;

@Entity
@Table(name = "filing")
public class Filing extends TenantScopedEntity {

    @Column(name = "issuer_id", nullable = false)
    private UUID issuerId;

    @Column(name = "merchant_banker_firm_id", nullable = false)
    private UUID merchantBankerFirmId;

    @Enumerated(EnumType.STRING)
    @Column(name = "exchange", nullable = false, length = 32)
    private Exchange exchange;

    @Column(name = "project_name", nullable = false, length = 256)
    private String projectName;

    @Column(name = "start_date", nullable = false)
    private LocalDate startDate;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 32)
    private FilingStatus status = FilingStatus.DRAFT;

    @Column(name = "rule_set_version_id")
    private UUID ruleSetVersionId;

    protected Filing() {}

    public Filing(UUID organizationId, UUID issuerId, UUID merchantBankerFirmId, Exchange exchange,
                  String projectName, LocalDate startDate, UUID ruleSetVersionId) {
        setOrganizationId(organizationId);
        this.issuerId = issuerId;
        this.merchantBankerFirmId = merchantBankerFirmId;
        this.exchange = exchange;
        this.projectName = projectName;
        this.startDate = startDate;
        this.ruleSetVersionId = ruleSetVersionId;
        this.status = FilingStatus.DRAFT;
    }

    void setStatus(FilingStatus status) {
        this.status = status;
    }

    void setRuleSetVersionId(UUID ruleSetVersionId) {
        this.ruleSetVersionId = ruleSetVersionId;
    }

    public FilingDto toDto() {
        return new FilingDto(getId(), getOrganizationId(), issuerId, merchantBankerFirmId, exchange,
                projectName, startDate, status, ruleSetVersionId, getCreatedAt(), getUpdatedAt());
    }

    public UUID getIssuerId() { return issuerId; }
    public UUID getMerchantBankerFirmId() { return merchantBankerFirmId; }
    public Exchange getExchange() { return exchange; }
    public String getProjectName() { return projectName; }
    public LocalDate getStartDate() { return startDate; }
    public FilingStatus getStatus() { return status; }
    public UUID getRuleSetVersionId() { return ruleSetVersionId; }
}
