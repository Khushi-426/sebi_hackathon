package com.platform.merchantbanker.internal;

import com.platform.audit.api.AuditEntry;
import com.platform.audit.api.AuditService;
import com.platform.merchantbanker.api.MandateDto;
import com.platform.merchantbanker.api.MerchantBankerFirmDto;
import com.platform.merchantbanker.api.MerchantBankerService;
import com.platform.merchantbanker.events.MandateCreated;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@Transactional
class MerchantBankerServiceImpl implements MerchantBankerService {

    private final MerchantBankerFirmRepository firmRepository;
    private final MandateRepository mandateRepository;
    private final AuditService auditService;
    private final ApplicationEventPublisher eventPublisher;

    MerchantBankerServiceImpl(MerchantBankerFirmRepository firmRepository,
                              MandateRepository mandateRepository,
                              AuditService auditService,
                              ApplicationEventPublisher eventPublisher) {
        this.firmRepository = firmRepository;
        this.mandateRepository = mandateRepository;
        this.auditService = auditService;
        this.eventPublisher = eventPublisher;
    }

    @Override
    public MerchantBankerFirmDto registerFirm(UUID organizationId, String firmName,
                                              String sebiRegistrationNo, LocalDate registrationValidTo) {
        if (firmRepository.existsBySebiRegistrationNo(sebiRegistrationNo)) {
            throw new IllegalArgumentException("Firm already registered for SEBI no: " + sebiRegistrationNo);
        }
        MerchantBankerFirm firm = new MerchantBankerFirm(organizationId, firmName,
                sebiRegistrationNo, registrationValidTo);
        firm = firmRepository.save(firm);
        auditService.record(AuditEntry.created("MERCHANT_BANKER_FIRM", firm.getId(), firmName));
        return firm.toDto();
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<MerchantBankerFirmDto> findFirm(UUID firmId) {
        return firmRepository.findById(firmId).map(MerchantBankerFirm::toDto);
    }

    @Override
    @Transactional(readOnly = true)
    public MerchantBankerFirmDto requireFirm(UUID firmId) {
        return firmRepository.findById(firmId).map(MerchantBankerFirm::toDto)
                .orElseThrow(() -> new IllegalArgumentException("Firm not found: " + firmId));
    }

    @Override
    @Transactional(readOnly = true)
    public boolean isRegistrationValid(UUID firmId, LocalDate date) {
        return firmRepository.findById(firmId)
                .map(f -> f.isRegistrationValidOn(date))
                .orElse(false);
    }

    @Override
    public MandateDto createMandate(UUID firmId, UUID issuerId, UUID filingId, String role) {
        MerchantBankerFirm firm = firmRepository.findById(firmId)
                .orElseThrow(() -> new IllegalArgumentException("Firm not found: " + firmId));
        if (!firm.isRegistrationValidOn(LocalDate.now())) {
            throw new IllegalStateException("SEBI registration lapsed for firm: " + firmId);
        }
        Mandate mandate = new Mandate(firmId, issuerId, filingId, role);
        mandate = mandateRepository.save(mandate);
        auditService.record(AuditEntry.created("MANDATE", mandate.getId(), role));
        eventPublisher.publishEvent(new MandateCreated(mandate.getId(), firmId, issuerId, filingId, role));
        return mandate.toDto();
    }

    @Override
    @Transactional(readOnly = true)
    public List<MandateDto> mandatesForFirm(UUID firmId) {
        return mandateRepository.findByMerchantBankerFirmId(firmId).stream()
                .map(Mandate::toDto).collect(Collectors.toList());
    }
}
