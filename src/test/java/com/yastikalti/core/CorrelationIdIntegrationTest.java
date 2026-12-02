package com.yastikalti.core;

import com.yastikalti.core.autoconfigure.YastikaltiCoreProperties;
import com.yastikalti.core.client.CorrelationIdInterceptor;
import com.yastikalti.core.web.filter.CorrelationIdFilter;
import java.io.IOException;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.slf4j.MDC;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.client.ClientHttpRequestExecution;
import org.springframework.mock.http.client.MockClientHttpRequest;
import org.springframework.mock.http.client.MockClientHttpResponse;
import org.springframework.mock.web.MockFilterChain;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;

import static org.assertj.core.api.Assertions.assertThat;

class CorrelationIdIntegrationTest {

    @AfterEach
    void clearMdc() {
        MDC.clear();
    }

    @Test
    void filterUsesConfiguredHeaderAndMdcKeyAndCleansUp() throws Exception {
        YastikaltiCoreProperties properties = new YastikaltiCoreProperties();
        properties.setCorrelationIdHeader("X-Request-Id");
        properties.setCorrelationIdMdcKey("requestId");

        CorrelationIdFilter filter = new CorrelationIdFilter(properties);
        MockHttpServletRequest request = new MockHttpServletRequest();
        request.addHeader("X-Request-Id", "req-12345");
        MockHttpServletResponse response = new MockHttpServletResponse();

        String[] capturedMdc = new String[1];
        MockFilterChain chain = new MockFilterChain() {
            @Override
            public void doFilter(jakarta.servlet.ServletRequest req, jakarta.servlet.ServletResponse res) {
                capturedMdc[0] = MDC.get("requestId");
            }
        };

        filter.doFilter(request, response, chain);

        assertThat(capturedMdc[0]).isEqualTo("req-12345");
        assertThat(response.getHeader("X-Request-Id")).isEqualTo("req-12345");
        assertThat(MDC.get("requestId")).isNull();
    }

    @Test
    void interceptorPropagatesConfiguredHeaderFromConfiguredMdcKey() throws IOException {
        YastikaltiCoreProperties properties = new YastikaltiCoreProperties();
        properties.setCorrelationIdHeader("X-Trace-Id");
        properties.setCorrelationIdMdcKey("traceId");

        MDC.put("traceId", "trace-999");

        CorrelationIdInterceptor interceptor = new CorrelationIdInterceptor(properties);
        MockClientHttpRequest request = new MockClientHttpRequest(HttpMethod.GET, "http://localhost/api/test");
        ClientHttpRequestExecution execution = (req, body) -> new MockClientHttpResponse(new byte[0], HttpStatus.OK);

        interceptor.intercept(request, new byte[0], execution);

        assertThat(request.getHeaders().getFirst("X-Trace-Id")).isEqualTo("trace-999");
    }
}
