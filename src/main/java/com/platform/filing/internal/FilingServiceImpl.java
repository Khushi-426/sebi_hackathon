package com.platform.filing.internal;

import com.platform.audit.api.AuditEntry;
import com.platform.audit.api.AuditService;
import com.platform.filing.api.CreateFilingCommand;
import com.platform.filing.api.FilingDto;
import com.platform.filing.api.FilingService;
import com.platform.filing.api.FilingStatus;
import com.platform.filing.api.FilingStatusHistoryDto;
import com.platform.filing.events.FilingCreated;
import com.platform.filing.events.FilingStatusChanged;
import com.platform.ruleengine.api.RuleCatalogService;
import com.platform.ruleengine.api.RuleSetVersionDto;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@Transactional
class FilingServiceImpl implements FilingService {

    private final FilingRepository filingRepository;
    private final FilingStatusHistoryRepository historyRepository;
    private final RuleCatalogService ruleCatalogService;
    private final AuditService auditService;
    private final ApplicationEventPublisher eventPublisher;

    FilingServiceImpl(FilingRepository filingRepository,
                      FilingStatusHistoryRepository historyRepository,
                      RuleCatalogService ruleCatalogService,
                      AuditService auditService,
                      ApplicationEventPublisher eventPublisher) {
        this.filingRepository = filingRepository;
        this.historyRepository = historyRepository;
        this.ruleCatalogService = ruleCatalogService;
        this.auditService = auditService;
        this.eventPublisher = eventPublisher;
    }

    @Override
    public FilingDto create(CreateFilingCommand command) {
        UUID pinnedRuleSet = ruleCatalogService
                .findLatestPublishedRuleSet(command.exchange().name(), command.startDate())
                .map(RuleSetVersionDto::id)
                .orElse(null);

        Filing filing = new Filing(command.organizationId(), command.issuerId(),
                command.merchantBankerFirmId(), command.exchange(), command.projectName(),
                command.startDate(), pinnedRuleSet);
        filing = filingRepository.save(filing);

        historyRepository.save(new FilingStatusHistory(filing.getId(), null, FilingStatus.DRAFT,
                null, "Filing created"));
        auditService.record(AuditEntry.created("FILING", filing.getId(), command.projectName()));

        eventPublisher.publishEvent(new FilingCreated(filing.getId(), filing.getOrganizationId(),
                filing.getIssuerId(), filing.getMerchantBankerFirmId(),
                filing.getExchange().name(), pinnedRuleSet));

        return filing.toDto();
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<FilingDto> find(UUID filingId) {
        return filingRepository.findById(filingId).map(Filing::toDto);
    }

    @Override
    @Transactional(readOnly = true)
    public FilingDto require(UUID filingId) {
        return filingRepository.findById(filingId).map(Filing::toDto)
                .orElseThrow(() -> new IllegalArgumentException("Filing not found: " + filingId));
    }

    @Override
    @Transactional(readOnly = true)
    public List<FilingDto> findByMerchantBankerFirm(UUID merchantBankerFirmId, FilingStatus status) {
        List<Filing> list = status != null
                ? filingRepository.findByMerchantBankerFirmIdAndStatus(merchantBankerFirmId, status)
                : filingRepository.findByMerchantBankerFirmId(merchantBankerFirmId);
        return list.stream().map(Filing::toDto).collect(Collectors.toList());
    }

    @Override
    public FilingDto transition(UUID filingId, FilingStatus target, UUID actorId, String reason) {
        Filing filing = filingRepository.findById(filingId)
                .orElseThrow(() -> new IllegalArgumentException("Filing not found: " + filingId));
        FilingStatus current = filing.getStatus();
        if (current == target) {
            return filing.toDto();
        }
        if (!current.canTransitionTo(target)) {
            // Illegal transition attempts are logged as security-relevant events (§3.6).
            auditService.record(AuditEntry.transition("FILING", filingId,
                    "REJECTED illegal transition " + current + " -> " + target));
            throw new IllegalStateException(
                    "Illegal filing transition " + current + " -> " + target + " for filing " + filingId);
        }
        filing.setStatus(target);
        filingRepository.save(filing);

        historyRepository.save(new FilingStatusHistory(filingId, current, target, actorId, reason));
        auditService.record(AuditEntry.transition("FILING", filingId, current + " -> " + target + ": " + reason));

        eventPublisher.publishEvent(new FilingStatusChanged(filingId, filing.getOrganizationId(),
                current.name(), target.name(), actorId));

        return filing.toDto();
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<UUID> getPinnedRuleSet(UUID filingId) {
        return filingRepository.findById(filingId).map(Filing::getRuleSetVersionId);
    }

    @Override
    public FilingDto repinRuleSet(UUID filingId, UUID ruleSetVersionId, UUID actorId, String reason) {
        Filing filing = filingRepository.findById(filingId)
                .orElseThrow(() -> new IllegalArgumentException("Filing not found: " + filingId));
        UUID previous = filing.getRuleSetVersionId();
        filing.setRuleSetVersionId(ruleSetVersionId);
        filingRepository.save(filing);
        auditService.record(AuditEntry.updated("FILING_RULE_SET", filingId,
                String.valueOf(previous), ruleSetVersionId + " (" + reason + ")"));
        return filing.toDto();
    }

    @Override
    @Transactional(readOnly = true)
    public List<FilingStatusHistoryDto> statusHistory(UUID filingId) {
        return historyRepository.findByFilingIdOrderByCreatedAtAsc(filingId).stream()
                .map(FilingStatusHistory::toDto).collect(Collectors.toList());
    }
}
