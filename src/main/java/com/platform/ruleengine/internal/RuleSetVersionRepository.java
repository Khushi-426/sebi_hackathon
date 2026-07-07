package com.platform.ruleengine.internal;

import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.Optional;
import java.util.UUID;

interface RuleSetVersionRepository extends JpaRepository<RuleSetVersion, UUID> {

    Optional<RuleSetVersion> findByNameAndDeletedAtIsNull(String name);

    Optional<RuleSetVersion> findFirstByExchangeScopeAndStatusAndEffectiveDateLessThanEqualAndDeletedAtIsNullOrderByEffectiveDateDesc(
            String exchangeScope, String status, LocalDate asOf);
}
