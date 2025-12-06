package com.netflix.common.config;

import jakarta.servlet.Filter;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.MDC;

import java.io.IOException;
import java.util.UUID;

/**
 * Filter that generates or propagates trace IDs for distributed tracing.
 */
public class TraceIdFilter implements Filter {

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {
        HttpServletRequest httpRequest = (HttpServletRequest) request;
        HttpServletResponse httpResponse = (HttpServletResponse) response;

        String traceId = httpRequest.getHeader(TracingConfig.TRACE_ID_HEADER);
        if (traceId == null || traceId.isEmpty()) {
            traceId = UUID.randomUUID().toString();
        }

        String spanId = UUID.randomUUID().toString().substring(0, 8);

        MDC.put(TracingConfig.TRACE_ID_MDC_KEY, traceId);
        MDC.put(TracingConfig.SPAN_ID_MDC_KEY, spanId);

        httpResponse.setHeader(TracingConfig.TRACE_ID_HEADER, traceId);
        httpResponse.setHeader(TracingConfig.SPAN_ID_HEADER, spanId);

        try {
            chain.doFilter(request, response);
        } finally {
            MDC.remove(TracingConfig.TRACE_ID_MDC_KEY);
            MDC.remove(TracingConfig.SPAN_ID_MDC_KEY);
        }
    }
}
