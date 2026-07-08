package com.platform.workflow.internal;

import com.platform.workflow.events.SlaBreached;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

/**
 * Periodic SLA sweep (§10.2). A missed sweep degrades to late-by-minutes, never never — timers are
 * plain rows recovered from Postgres. Each ARMED timer past its deadline raises a breach into the
 * unified exception queue via {@link SlaBreached}.
 */
@Component
class SlaSweepScheduler {

    private final SlaTimerRepository slaTimerRepository;
    private final WorkflowInstanceRepository instanceRepository;
    private final ApplicationEventPublisher eventPublisher;

    SlaSweepScheduler(SlaTimerRepository slaTimerRepository,
                      WorkflowInstanceRepository instanceRepository,
                      ApplicationEventPublisher eventPublisher) {
        this.slaTimerRepository = slaTimerRepository;
        this.instanceRepository = instanceRepository;
        this.eventPublisher = eventPublisher;
    }

    @Scheduled(fixedDelayString = "${workflow.sla-sweep-interval-ms:60000}")
    @Transactional
    void sweep() {
        List<SlaTimer> due = slaTimerRepository.findByStatusAndDueAtBefore("ARMED", Instant.now());
        for (SlaTimer timer : due) {
            timer.markBreached();
            slaTimerRepository.save(timer);
            Optional<WorkflowInstance> instance = instanceRepository.findById(timer.getInstanceId());
            instance.ifPresent(wi -> eventPublisher.publishEvent(new SlaBreached(
                    wi.getId(), wi.getOrganizationId(), wi.getFilingId(),
                    wi.getDefinitionName(), timer.getState(), timer.getSeverity())));
        }
    }
}
