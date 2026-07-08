package com.platform.merchantbanker.internal;

import com.platform.merchantbanker.api.MerchantBankerFirmDto;
import com.platform.shared.domain.TenantScopedEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;

import java.time.LocalDate;
import java.util.UUID;

@Entity
@Table(name = "merchant_banker_firm")
public class MerchantBankerFirm extends TenantScopedEntity {

    @Column(name = "firm_name", nullable = false, length = 256)
    private String firmName;

    @Column(name = "sebi_registration_no", nullable = false, unique = true, length = 64)
    private String sebiRegistrationNo;

    @Column(name = "registration_valid_to")
    private LocalDate registrationValidTo;

    protected MerchantBankerFirm() {}

    public MerchantBankerFirm(UUID organizationId, String firmName, String sebiRegistrationNo,
                              LocalDate registrationValidTo) {
        setOrganizationId(organizationId);
        this.firmName = firmName;
        this.sebiRegistrationNo = sebiRegistrationNo;
        this.registrationValidTo = registrationValidTo;
    }

    public MerchantBankerFirmDto toDto() {
        return new MerchantBankerFirmDto(getId(), getOrganizationId(), firmName, sebiRegistrationNo,
                registrationValidTo, getCreatedAt(), getUpdatedAt());
    }

    boolean isRegistrationValidOn(LocalDate date) {
        return registrationValidTo == null || !registrationValidTo.isBefore(date);
    }
}
