package com.yastikalti.core.util;

/**
 * Varsayılan sabit değerler. Çalışma zamanında {@code YastikaltiCoreProperties} üzerinden özelleştirilebilir.
 */
public final class CoreConstants {

    public static final String CORRELATION_ID_HEADER = "X-Correlation-Id";
    public static final String CORRELATION_ID_MDC_KEY = "correlationId";

    private CoreConstants() {
    }
}
