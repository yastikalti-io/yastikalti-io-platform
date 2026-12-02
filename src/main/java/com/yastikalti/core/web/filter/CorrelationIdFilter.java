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

// Gelen her HTTP isteği için correlation ID üreten veya taşıyan, MDC ve yanıt başlığına ekleyen filtre.
@Order(Ordered.HIGHEST_PRECEDENCE)
public class CorrelationIdFilter extends OncePerRequestFilter {

    private final YastikaltiCoreProperties properties;

    public CorrelationIdFilter() {
        this(new YastikaltiCoreProperties());
    }

    public CorrelationIdFilter(YastikaltiCoreProperties properties) {
        this.properties = properties != null ? properties : new YastikaltiCoreProperties();
    }

    // İstek boyunca correlation ID'yi MDC ve yanıt başlığında tutar, işlem bitince MDC'yi temizler.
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

    // Gelen başlıkta geçerli bir correlation ID varsa onu döner, yoksa yeni bir UUID üretir.
    private String resolveCorrelationId(HttpServletRequest request, String headerName) {
        String headerValue = request.getHeader(headerName);
        if (headerValue == null || headerValue.isBlank()) {
            return UUID.randomUUID().toString();
        }
        return headerValue.trim();
    }
}
