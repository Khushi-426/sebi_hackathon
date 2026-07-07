package com.platform.organization.internal;

import com.platform.audit.api.AuditEntry;
import com.platform.audit.api.AuditService;
import com.platform.organization.api.OrganizationRef;
import com.platform.organization.api.OrganizationService;
import com.platform.organization.api.OrganizationType;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;
import java.util.UUID;

@Service
class OrganizationServiceImpl implements OrganizationService {

    private final OrganizationRepository repository;
    private final AuditService auditService;

    OrganizationServiceImpl(OrganizationRepository repository, AuditService auditService) {
        this.repository = repository;
        this.auditService = auditService;
    }

    @Override
    @Transactional
    public OrganizationRef create(String name, OrganizationType type) {
        Organization org = repository.save(new Organization(name, type));
        auditService.record(AuditEntry.created("organization", org.getId(), type.name()));
        return toRef(org);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<OrganizationRef> find(UUID organizationId) {
        return repository.findById(organizationId)
                .filter(org -> !org.isDeleted())
                .map(OrganizationServiceImpl::toRef);
    }

    @Override
    @Transactional(readOnly = true)
    public OrganizationRef require(UUID organizationId) {
        return find(organizationId)
                .orElseThrow(() -> new IllegalArgumentException("Unknown organization: " + organizationId));
    }

    private static OrganizationRef toRef(Organization org) {
        return new OrganizationRef(org.getId(), org.getName(), org.getType());
    }
}
