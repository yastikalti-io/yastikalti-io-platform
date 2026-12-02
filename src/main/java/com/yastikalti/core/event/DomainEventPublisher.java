package com.yastikalti.core.event;

import com.yastikalti.core.util.CoreConstants;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;
import org.springframework.context.ApplicationEventPublisher;

public class DomainEventPublisher {

    private static final Logger log = LoggerFactory.getLogger(DomainEventPublisher.class);
    private final ApplicationEventPublisher eventPublisher;

    public DomainEventPublisher(ApplicationEventPublisher eventPublisher) {
        this.eventPublisher = eventPublisher;
    }

    public void publish(DomainEvent event) {
        if (event == null) {
            return;
        }
        log.debug(
                "Publishing domain event type={} id={} correlationId={}",
                event.eventType(),
                event.eventId(),
                MDC.get(CoreConstants.CORRELATION_ID_MDC_KEY)
        );
        eventPublisher.publishEvent(event);
    }
}