package com.yastikalti.core.client;

import com.yastikalti.core.autoconfigure.YastikaltiCoreProperties;
import java.io.IOException;
import java.util.UUID;
import org.slf4j.MDC;
import org.springframework.http.HttpRequest;
import org.springframework.http.client.ClientHttpRequestExecution;
import org.springframework.http.client.ClientHttpRequestInterceptor;
import org.springframework.http.client.ClientHttpResponse;

// Giden HTTP isteklerine mevcut MDC bağlamındaki correlation ID başlığını ekleyen interceptor.
public class CorrelationIdInterceptor implements ClientHttpRequestInterceptor {

    private final YastikaltiCoreProperties properties;

    public CorrelationIdInterceptor() {
        this(new YastikaltiCoreProperties());
    }

    public CorrelationIdInterceptor(YastikaltiCoreProperties properties) {
        this.properties = properties != null ? properties : new YastikaltiCoreProperties();
    }

    @Override
    public ClientHttpResponse intercept(
            HttpRequest request,
            byte[] body,
            ClientHttpRequestExecution execution
    ) throws IOException {
        String correlationId = MDC.get(properties.getCorrelationIdMdcKey());
        if (correlationId == null || correlationId.isBlank()) {
            correlationId = UUID.randomUUID().toString();
        }
        request.getHeaders().set(properties.getCorrelationIdHeader(), correlationId);
        return execution.execute(request, body);
    }
}
