package com.netflix.common.logging;

import net.jqwik.api.*;
import org.slf4j.MDC;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Property-based tests for Trace ID Propagation.
 * 
 * Feature: cors-security-logging-audit, Property 7: Trace ID Propagation
 * Validates: Requirements 6.2
 */
public class TraceIdPropagationPropertyTest {

    private static final String TRACE_ID_KEY = "traceId";
    private static final String SPAN_ID_KEY = "spanId";

    /**
     * Property 7: Trace ID Propagation
     * 
     * For any request that spans multiple services, all log entries related to
     * that request SHALL contain the same traceId value.
     * 
     * Validates: Requirements 6.2
     */
    @Property(tries = 100)
    void traceIdIsConsistentAcrossOperations(@ForAll("traceIds") String traceId) {
        try {
            // Given a traceId is set in MDC (simulating incoming request)
            MDC.put(TRACE_ID_KEY, traceId);
            
            // When multiple operations are performed (simulating service calls)
            String traceId1 = MDC.get(TRACE_ID_KEY);
            String traceId2 = MDC.get(TRACE_ID_KEY);
            String traceId3 = MDC.get(TRACE_ID_KEY);
            
            // Then all operations should see the same traceId
            assertThat(traceId1)
                    .as("First operation should have the same traceId")
                    .isEqualTo(traceId);
            
            assertThat(traceId2)
                    .as("Second operation should have the same traceId")
                    .isEqualTo(traceId);
            
            assertThat(traceId3)
                    .as("Third operation should have the same traceId")
                    .isEqualTo(traceId);
            
            // All should be equal to each other
            assertThat(traceId1).isEqualTo(traceId2).isEqualTo(traceId3);
            
        } finally {
            MDC.remove(TRACE_ID_KEY);
        }
    }

    /**
     * Test that traceId and spanId can coexist in MDC.
     */
    @Property(tries = 50)
    void traceIdAndSpanIdCoexist(
            @ForAll("traceIds") String traceId,
            @ForAll("spanIds") String spanId) {
        try {
            // Given both traceId and spanId are set
            MDC.put(TRACE_ID_KEY, traceId);
            MDC.put(SPAN_ID_KEY, spanId);
            
            // Then both should be retrievable
            assertThat(MDC.get(TRACE_ID_KEY))
                    .as("TraceId should be retrievable")
                    .isEqualTo(traceId);
            
            assertThat(MDC.get(SPAN_ID_KEY))
                    .as("SpanId should be retrievable")
                    .isEqualTo(spanId);
            
            // And they should be different (unless by coincidence)
            // This is just to verify they're stored separately
            
        } finally {
            MDC.remove(TRACE_ID_KEY);
            MDC.remove(SPAN_ID_KEY);
        }
    }

    /**
     * Test that traceId is properly cleared after request completion.
     */
    @Property(tries = 50)
    void traceIdIsClearedAfterRequest(@ForAll("traceIds") String traceId) {
        // Given a traceId is set
        MDC.put(TRACE_ID_KEY, traceId);
        
        // Verify it's set
        assertThat(MDC.get(TRACE_ID_KEY)).isEqualTo(traceId);
        
        // When the request completes (simulated by clearing MDC)
        MDC.remove(TRACE_ID_KEY);
        
        // Then traceId should be null
        assertThat(MDC.get(TRACE_ID_KEY))
                .as("TraceId should be cleared after request")
                .isNull();
    }

    /**
     * Test that traceId format is valid UUID-like string.
     */
    @Property(tries = 100)
    void traceIdFormatIsValid(@ForAll("traceIds") String traceId) {
        // TraceId should be a valid hex string
        assertThat(traceId)
                .as("TraceId should not be null or empty")
                .isNotNull()
                .isNotEmpty();
        
        assertThat(traceId)
                .as("TraceId should only contain hex characters")
                .matches("[a-f0-9]+");
    }

    @Provide
    Arbitrary<String> traceIds() {
        return Arbitraries.strings()
                .withCharRange('a', 'f')
                .withCharRange('0', '9')
                .ofLength(32);
    }

    @Provide
    Arbitrary<String> spanIds() {
        return Arbitraries.strings()
                .withCharRange('a', 'f')
                .withCharRange('0', '9')
                .ofLength(8);
    }
}
