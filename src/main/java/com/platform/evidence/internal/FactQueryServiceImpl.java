package com.platform.evidence.internal;

import com.platform.evidence.api.ExtractedFactDto;
import com.platform.evidence.api.FactQueryService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
@Transactional(readOnly = true)
class FactQueryServiceImpl implements FactQueryService {

    private final ExtractedFactRepository repository;

    FactQueryServiceImpl(ExtractedFactRepository repository) {
        this.repository = repository;
    }

    @Override
    public Optional<ExtractedFactDto> findById(UUID factId) {
        return repository.findById(factId)
                .filter(f -> f.getDeletedAt() == null)
                .map(ExtractedFact::toDto);
    }

    @Override
    public List<ExtractedFactDto> findByFiling(UUID filingId) {
        return repository.findByFilingIdAndDeletedAtIsNull(filingId).stream()
                .map(ExtractedFact::toDto)
                .toList();
    }

    @Override
    public List<ExtractedFactDto> findByFilingAndEntityType(UUID filingId, String entityType) {
        return repository.findByFilingIdAndEntityTypeAndDeletedAtIsNull(filingId, entityType).stream()
                .map(ExtractedFact::toDto)
                .toList();
    }

    @Override
    public List<ExtractedFactDto> findByLogicalIdentity(UUID filingId, String entityType, String entityRef, String fieldName) {
        return repository.findByFilingIdAndEntityTypeAndEntityRefAndFieldNameAndDeletedAtIsNull(filingId, entityType, entityRef, fieldName).stream()
                .map(ExtractedFact::toDto)
                .toList();
    }

    @Override
    public List<ExtractedFactDto> findByDocument(UUID sourceDocumentId) {
        return repository.findBySourceDocumentIdAndDeletedAtIsNull(sourceDocumentId).stream()
                .map(ExtractedFact::toDto)
                .toList();
    }

    @Override
    public List<ExtractedFactDto> findByFilingAndMinStatus(UUID filingId, String minVerificationStatus) {
        List<String> validStatuses = switch (minVerificationStatus) {
            case "EXTRACTED" -> List.of("EXTRACTED", "USER_CONFIRMED", "CROSS_VALIDATED", "PROFESSIONAL_CERTIFIED");
            case "USER_CONFIRMED" -> List.of("USER_CONFIRMED", "CROSS_VALIDATED", "PROFESSIONAL_CERTIFIED");
            case "CROSS_VALIDATED" -> List.of("CROSS_VALIDATED", "PROFESSIONAL_CERTIFIED");
            case "PROFESSIONAL_CERTIFIED" -> List.of("PROFESSIONAL_CERTIFIED");
            default -> List.of(minVerificationStatus);
        };

        return repository.findByFilingIdAndVerificationStatusInAndDeletedAtIsNull(filingId, validStatuses).stream()
                .map(ExtractedFact::toDto)
                .toList();
    }
}
