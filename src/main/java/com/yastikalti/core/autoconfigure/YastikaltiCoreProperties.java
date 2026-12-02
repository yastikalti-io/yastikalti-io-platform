package com.yastikalti.core.autoconfigure;

import com.yastikalti.core.util.CoreConstants;
import org.springframework.boot.context.properties.ConfigurationProperties;

// YastikAlti core modülü için dışa açılan konfigürasyon özelliklerini tutan sınıf.
@ConfigurationProperties(prefix = "yastikalti.core")
public class YastikaltiCoreProperties {

    private String correlationIdHeader = CoreConstants.CORRELATION_ID_HEADER;
    private String correlationIdMdcKey = CoreConstants.CORRELATION_ID_MDC_KEY;
    private boolean auditEnabled = true;

    // Correlation ID için kullanılan HTTP başlık adını döner.
    public String getCorrelationIdHeader() {
        return correlationIdHeader;
    }

    // Correlation ID için kullanılan HTTP başlık adını günceller.
    public void setCorrelationIdHeader(String correlationIdHeader) {
        this.correlationIdHeader = correlationIdHeader;
    }

    // Correlation ID için kullanılan MDC anahtar adını döner.
    public String getCorrelationIdMdcKey() {
        return correlationIdMdcKey;
    }

    // Correlation ID için kullanılan MDC anahtar adını günceller.
    public void setCorrelationIdMdcKey(String correlationIdMdcKey) {
        this.correlationIdMdcKey = correlationIdMdcKey;
    }

    // Denetim (audit) özelliğinin aktif olup olmadığını döner.
    public boolean isAuditEnabled() {
        return auditEnabled;
    }

    // Denetim (audit) özelliğini açar veya kapatır.
    public void setAuditEnabled(boolean auditEnabled) {
        this.auditEnabled = auditEnabled;
    }
}