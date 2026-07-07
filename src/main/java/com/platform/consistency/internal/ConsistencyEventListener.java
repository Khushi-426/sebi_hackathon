package com.platform.consistency.internal;

import com.platform.consistency.api.ConsistencyService;
import com.platform.evidence.events.FactConfirmed;
import com.platform.evidence.events.FactCreated;
import com.platform.evidence.events.FactUpdated;
import com.platform.registry.events.RegistrySnapshotReceived;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
class ConsistencyEventListener {

    private final ConsistencyService consistencyService;

    ConsistencyEventListener(ConsistencyService consistencyService) {
        this.consistencyService = consistencyService;
    }

    @EventListener
    @Transactional
    public void onFactCreated(FactCreated event) {
        if (event.filingId() != null && event.organizationId() != null) {
            consistencyService.evaluateFiling(event.organizationId(), event.filingId());
        }
    }

    @EventListener
    @Transactional
    public void onFactUpdated(FactUpdated event) {
        if (event.filingId() != null && event.organizationId() != null) {
            consistencyService.evaluateFiling(event.organizationId(), event.filingId());
        }
    }

    @EventListener
    @Transactional
    public void onFactConfirmed(FactConfirmed event) {
        if (event.filingId() != null && event.organizationId() != null) {
            consistencyService.evaluateFiling(event.organizationId(), event.filingId());
        }
    }

    @EventListener
    @Transactional
    public void onRegistrySnapshotReceived(RegistrySnapshotReceived event) {
        if (event.filingId() != null && event.organizationId() != null) {
            consistencyService.evaluateFiling(event.organizationId(), event.filingId());
        }
    }
}
