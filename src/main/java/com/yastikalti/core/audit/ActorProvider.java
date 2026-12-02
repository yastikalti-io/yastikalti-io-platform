package com.yastikalti.core.audit;

/**
 * Provides the current actor identifier for audit logs without coupling core to a specific security framework.
 */
@FunctionalInterface
public interface ActorProvider {

    String currentActor();
}
