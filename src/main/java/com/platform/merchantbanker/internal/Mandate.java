package com.platform.merchantbanker.internal;

import com.platform.merchantbanker.api.MandateDto;
import com.platform.shared.domain.BaseEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;

import java.util.UUID;

@Entity
@Table(name = "mandate")
public class Mandate extends BaseEntity {

    @Column(name = "merchant_banker_firm_id", nullable = false)
    private UUID merchantBankerFirmId;

    @Column(name = "issuer_id", nullable = false)
    private UUID issuerId;

    @Column(name = "filing_id")
    private UUID filingId;

    @Column(name = "role", nullable = false, length = 64)
    private String role;

    @Column(name = "status", nullable = false, length = 32)
    private String status = "ACTIVE";

    protected Mandate() {}

    public Mandate(UUID merchantBankerFirmId, UUID issuerId, UUID filingId, String role) {
        this.merchantBankerFirmId = merchantBankerFirmId;
        this.issuerId = issuerId;
        this.filingId = filingId;
        this.role = role;
        this.status = "ACTIVE";
    }

    public MandateDto toDto() {
        return new MandateDto(getId(), merchantBankerFirmId, issuerId, filingId, role, status, getCreatedAt());
    }
}
