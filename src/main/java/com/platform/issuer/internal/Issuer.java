package com.platform.issuer.internal;

import com.platform.issuer.api.IssuerDto;
import com.platform.issuer.api.IssuerRef;
import com.platform.shared.domain.TenantScopedEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;

import java.time.LocalDate;

@Entity
@Table(name = "issuer")
public class Issuer extends TenantScopedEntity {

    @Column(name = "cin", nullable = false, unique = true, length = 21)
    private String cin;

    @Column(name = "pan", length = 10)
    private String pan;

    @Column(name = "gstin", length = 15)
    private String gstin;

    @Column(name = "legal_name", nullable = false, length = 256)
    private String legalName;

    @Column(name = "nic_code", length = 8)
    private String nicCode;

    @Column(name = "incorporation_date")
    private LocalDate incorporationDate;

    @Column(name = "registered_office", length = 512)
    private String registeredOffice;

    protected Issuer() {}

    public Issuer(java.util.UUID organizationId, String cin, String pan, String gstin, String legalName,
                  String nicCode, LocalDate incorporationDate, String registeredOffice) {
        setOrganizationId(organizationId);
        this.cin = cin;
        this.pan = pan;
        this.gstin = gstin;
        this.legalName = legalName;
        this.nicCode = nicCode;
        this.incorporationDate = incorporationDate;
        this.registeredOffice = registeredOffice;
    }

    public IssuerDto toDto() {
        return new IssuerDto(getId(), getOrganizationId(), cin, pan, gstin, legalName, nicCode,
                incorporationDate, registeredOffice, getCreatedAt(), getUpdatedAt());
    }

    public IssuerRef toRef() {
        return new IssuerRef(getId(), cin, legalName);
    }

    public String getCin() { return cin; }
    public String getLegalName() { return legalName; }
}
