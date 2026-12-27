package br.com.specialist.starter.correlation;

import java.io.IOException;
import java.util.UUID;

import org.slf4j.MDC;
import org.springframework.web.filter.OncePerRequestFilter;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

public class CorrelationIdFilter extends OncePerRequestFilter {

    private final CorrelationIdProperties properties;

    public CorrelationIdFilter(CorrelationIdProperties properties) {
        this.properties = properties;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
            throws ServletException, IOException {
        String correlationId = request.getHeader(properties.header());
        if (correlationId == null || correlationId.isBlank()) {
            correlationId = UUID.randomUUID().toString();
        }
        MDC.put(properties.mdcKey(), correlationId);
        response.setHeader(properties.header(), correlationId);
        try {
            filterChain.doFilter(request, response);
        } finally {
            MDC.remove(properties.mdcKey());
        }
    }
}
