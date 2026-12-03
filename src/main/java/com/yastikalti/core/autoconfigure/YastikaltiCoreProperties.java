package com.yastikalti.core.autoconfigure;

import com.yastikalti.core.util.CoreConstants;
import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;

@Getter
@Setter
@ConfigurationProperties(prefix = "yastikalti.core")
public class YastikaltiCoreProperties {

    private String correlationIdHeader = CoreConstants.CORRELATION_ID_HEADER;
    private String correlationIdMdcKey = CoreConstants.CORRELATION_ID_MDC_KEY;
    private boolean auditEnabled = true;
}
