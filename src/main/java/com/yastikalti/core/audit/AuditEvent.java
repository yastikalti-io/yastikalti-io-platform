package com.yastikalti.core.audit;

import java.time.Instant;

public record AuditEvent(
        String action,
        String actor,
        String correlationId,
        Object target,
        Instant occurredAt
) {
}