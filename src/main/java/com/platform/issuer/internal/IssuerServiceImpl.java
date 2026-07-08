package com.platform.issuer.internal;

import com.platform.audit.api.AuditEntry;
import com.platform.audit.api.AuditService;
import com.platform.issuer.api.CreateIssuerCommand;
import com.platform.issuer.api.IssuerDto;
import com.platform.issuer.api.IssuerRef;
import com.platform.issuer.api.IssuerService;
import com.platform.issuer.api.PartyDto;
import com.platform.issuer.api.PartyType;
import com.platform.issuer.events.IssuerProfileUpdated;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@Transactional
class IssuerServiceImpl implements IssuerService {

    private final IssuerRepository issuerRepository;
    private final IssuerPartyRepository partyRepository;
    private final AuditService auditService;
    private final ApplicationEventPublisher eventPublisher;

    IssuerServiceImpl(IssuerRepository issuerRepository,
                      IssuerPartyRepository partyRepository,
                      AuditService auditService,
                      ApplicationEventPublisher eventPublisher) {
        this.issuerRepository = issuerRepository;
        this.partyRepository = partyRepository;
        this.auditService = auditService;
        this.eventPublisher = eventPublisher;
    }

    @Override
    public IssuerDto create(CreateIssuerCommand command) {
        CinValidator.requireValid(command.cin());
        if (issuerRepository.existsByCin(command.cin())) {
            throw new IllegalArgumentException("Issuer already exists for CIN: " + command.cin());
        }
        Issuer issuer = new Issuer(command.organizationId(), command.cin(), command.pan(),
                command.gstin(), command.legalName(), command.nicCode(),
                command.incorporationDate(), command.registeredOffice());
        issuer = issuerRepository.save(issuer);

        auditService.record(AuditEntry.created("ISSUER", issuer.getId(), command.legalName()));
        eventPublisher.publishEvent(new IssuerProfileUpdated(issuer.getId(),
                issuer.getOrganizationId(), issuer.getCin()));

        return issuer.toDto();
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<IssuerDto> find(UUID issuerId) {
        return issuerRepository.findById(issuerId).map(Issuer::toDto);
    }

    @Override
    @Transactional(readOnly = true)
    public IssuerDto require(UUID issuerId) {
        return issuerRepository.findById(issuerId).map(Issuer::toDto)
                .orElseThrow(() -> new IllegalArgumentException("Issuer not found: " + issuerId));
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<IssuerRef> findRef(UUID issuerId) {
        return issuerRepository.findById(issuerId).map(Issuer::toRef);
    }

    @Override
    public PartyDto addParty(UUID issuerId, PartyType partyType, String name, String identifier, String role) {
        if (!issuerRepository.existsById(issuerId)) {
            throw new IllegalArgumentException("Issuer not found: " + issuerId);
        }
        IssuerParty party = new IssuerParty(issuerId, partyType, name, identifier, role);
        party = partyRepository.save(party);
        auditService.record(AuditEntry.created("ISSUER_PARTY", party.getId(), partyType + ":" + name));
        return party.toDto();
    }

    @Override
    @Transactional(readOnly = true)
    public List<PartyDto> parties(UUID issuerId, PartyType partyType) {
        List<IssuerParty> list = partyType != null
                ? partyRepository.findByIssuerIdAndPartyType(issuerId, partyType)
                : partyRepository.findByIssuerId(issuerId);
        return list.stream().map(IssuerParty::toDto).collect(Collectors.toList());
    }
}
