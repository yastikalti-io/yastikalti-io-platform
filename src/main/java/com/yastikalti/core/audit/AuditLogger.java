package com.yastikalti.core.audit;

import com.yastikalti.core.util.CoreConstants;
import java.time.Instant;
import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.annotation.AfterReturning;
import org.aspectj.lang.annotation.Aspect;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;

/**
 * Aspect that records structured audit events for methods annotated with {@link Auditable}.
 */
@Aspect
public class AuditLogger {

    private static final Logger log = LoggerFactory.getLogger(AuditLogger.class);
    private final ActorProvider actorProvider;

    public AuditLogger(ActorProvider actorProvider) {
        this.actorProvider = actorProvider;
    }

    @AfterReturning(pointcut = "@annotation(auditable)", returning = "result")
    public void logAudit(JoinPoint joinPoint, Auditable auditable, Object result) {
        String actor = resolveActor();
        String correlationId = MDC.get(CoreConstants.CORRELATION_ID_MDC_KEY);
        Object target = result != null ? result : joinPoint.getArgs();

        AuditEvent event = new AuditEvent(
                auditable.action(),
                actor,
                correlationId,
                target,
                Instant.now()
        );
        log.info("AUDIT event={}", event);
    }

    private String resolveActor() {
        String actor = actorProvider != null ? actorProvider.currentActor() : null;
        return (actor != null && !actor.isBlank()) ? actor : "SYSTEM";
    }
}
