package com.netflix.gateway.filter;

import io.micrometer.tracing.Span;
import io.micrometer.tracing.Tracer;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.slf4j.MDC;
import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.cloud.gateway.filter.GlobalFilter;
import org.springframework.core.Ordered;
import org.springframework.http.server.reactive.ServerHttpRequest;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

import java.util.UUID;

/**
 * Global filter that integrates with Brave/Micrometer tracing for distributed tracing.
 * Propagates trace context to downstream services and adds trace IDs to response headers.
 * Also ensures traceId and spanId are available in MDC for logging.
 */
@Component
@Slf4j
@RequiredArgsConstructor
public class TraceIdFilter implements GlobalFilter, Ordered {

    public static final String TRACE_ID_HEADER = "X-Trace-Id";
    public static final String SPAN_ID_HEADER = "X-Span-Id";
    public static final String B3_TRACE_ID_HEADER = "X-B3-TraceId";
    public static final String B3_SPAN_ID_HEADER = "X-B3-SpanId";
    public static final String B3_SAMPLED_HEADER = "X-B3-Sampled";

    private final Tracer tracer;

    @Override
    public Mono<Void> filter(ServerWebExchange exchange, GatewayFilterChain chain) {
        // Get current span from Brave tracer
        Span currentSpan = tracer.currentSpan();
        
        String traceId;
        String spanId;
        
        if (currentSpan != null && currentSpan.context() != null) {
            // Use Brave's trace context
            traceId = currentSpan.context().traceId();
            spanId = currentSpan.context().spanId();
        } else {
            // Fallback: check for existing headers or generate new IDs
            traceId = exchange.getRequest().getHeaders().getFirst(B3_TRACE_ID_HEADER);
            if (traceId == null || traceId.isEmpty()) {
                traceId = exchange.getRequest().getHeaders().getFirst(TRACE_ID_HEADER);
            }
            if (traceId == null || traceId.isEmpty()) {
                traceId = UUID.randomUUID().toString().replace("-", "");
            }
            spanId = UUID.randomUUID().toString().substring(0, 16).replace("-", "");
        }
        
        final String finalTraceId = traceId;
        final String finalSpanId = spanId;
        
        // Add trace context to MDC for logging
        MDC.put("traceId", finalTraceId);
        MDC.put("spanId", finalSpanId);
        
        // Add trace headers for downstream services (both custom and B3 format)
        ServerHttpRequest mutatedRequest = exchange.getRequest().mutate()
                .header(TRACE_ID_HEADER, finalTraceId)
                .header(SPAN_ID_HEADER, finalSpanId)
                .header(B3_TRACE_ID_HEADER, finalTraceId)
                .header(B3_SPAN_ID_HEADER, finalSpanId)
                .header(B3_SAMPLED_HEADER, "1")
                .build();
        
        ServerWebExchange mutatedExchange = exchange.mutate()
                .request(mutatedRequest)
                .build();
        
        // Add trace ID to response headers
        mutatedExchange.getResponse().getHeaders().add(TRACE_ID_HEADER, finalTraceId);
        mutatedExchange.getResponse().getHeaders().add(SPAN_ID_HEADER, finalSpanId);

        log.debug("Processing request with traceId={}, spanId={}, path={}", 
                finalTraceId, finalSpanId, exchange.getRequest().getPath());
        
        return chain.filter(mutatedExchange)
                .doFinally(signalType -> {
                    // Clean up MDC after request completes
                    MDC.remove("traceId");
                    MDC.remove("spanId");
                });
    }

    @Override
    public int getOrder() {
        // Run before other filters to ensure trace ID is available
        return Ordered.HIGHEST_PRECEDENCE;
    }
}
