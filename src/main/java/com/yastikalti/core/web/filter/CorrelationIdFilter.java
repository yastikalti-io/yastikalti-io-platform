package com.yastikalti.core.web.filter;

import com.yastikalti.core.autoconfigure.YastikaltiCoreProperties;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.UUID;
import org.slf4j.MDC;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.web.filter.OncePerRequestFilter;

@Order(Ordered.HIGHEST_PRECEDENCE)
public class CorrelationIdFilter extends OncePerRequestFilter {

    private final YastikaltiCoreProperties properties;

    public CorrelationIdFilter() {
        this(new YastikaltiCoreProperties());
    }

    public CorrelationIdFilter(YastikaltiCoreProperties properties) {
        this.properties = properties != null ? properties : new YastikaltiCoreProperties();
    }

    @Override
    protected void doFilterInternal(
            HttpServletRequest request,
            HttpServletResponse response,
            FilterChain filterChain
    ) throws ServletException, IOException {
        String headerName = properties.getCorrelationIdHeader();
        String mdcKey = properties.getCorrelationIdMdcKey();
        String correlationId = resolveCorrelationId(request, headerName);

        MDC.put(mdcKey, correlationId);
        response.setHeader(headerName, correlationId);

        try {
            filterChain.doFilter(request, response);
        } finally {
            MDC.remove(mdcKey);
        }
    }

    private String resolveCorrelationId(HttpServletRequest request, String headerName) {
        String headerValue = request.getHeader(headerName);
        if (headerValue == null || headerValue.isBlank()) {
            return UUID.randomUUID().toString();
        }
        return headerValue.trim();
    }
}
