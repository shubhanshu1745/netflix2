package com.netflix.common.error;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.netflix.common.dto.ApiResponse;
import net.jqwik.api.*;

import java.time.Instant;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Property-based tests for Error Response Structure.
 * 
 * Feature: cors-security-logging-audit, Property 9: Error Response Structure Consistency
 * Validates: Requirements 8.1, 8.2, 8.3, 8.4, 8.6
 */
public class ErrorResponsePropertyTest {

    private final ObjectMapper objectMapper = new ObjectMapper();

    /**
     * Property 9: Error Response Structure Consistency
     * 
     * For any error response (4xx or 5xx), the response body SHALL be valid JSON
     * containing at minimum: code, message, and timestamp fields.
     * 
     * Validates: Requirements 8.1, 8.2, 8.3, 8.4, 8.6
     */
    @Property(tries = 100)
    void errorResponseContainsRequiredFields(
            @ForAll("errorMessages") String message,
            @ForAll("errorCodes") String errorCode,
            @ForAll("traceIds") String traceId) throws Exception {
        
        // Given an error response built using ApiResponse
        ApiResponse<Void> errorResponse = ApiResponse.<Void>builder()
                .success(false)
                .message(message)
                .errorCode(errorCode)
                .traceId(traceId)
                .timestamp(Instant.now())
                .build();
        
        // When serialized to JSON
        String json = objectMapper.writeValueAsString(errorResponse);
        JsonNode jsonNode = objectMapper.readTree(json);
        
        // Then it should contain required fields
        assertThat(jsonNode.has("success"))
                .as("Error response should have 'success' field")
                .isTrue();
        
        assertThat(jsonNode.get("success").asBoolean())
                .as("Error response 'success' should be false")
                .isFalse();
        
        assertThat(jsonNode.has("message"))
                .as("Error response should have 'message' field")
                .isTrue();
        
        assertThat(jsonNode.get("message").asText())
                .as("Error response 'message' should match input")
                .isEqualTo(message);
        
        assertThat(jsonNode.has("errorCode"))
                .as("Error response should have 'errorCode' field")
                .isTrue();
        
        assertThat(jsonNode.get("errorCode").asText())
                .as("Error response 'errorCode' should match input")
                .isEqualTo(errorCode);
        
        assertThat(jsonNode.has("timestamp"))
                .as("Error response should have 'timestamp' field")
                .isTrue();
        
        assertThat(jsonNode.get("timestamp").asText())
                .as("Error response 'timestamp' should not be empty")
                .isNotEmpty();
    }

    /**
     * Test that error responses are valid JSON.
     */
    @Property(tries = 50)
    void errorResponseIsValidJson(
            @ForAll("errorMessages") String message,
            @ForAll("errorCodes") String errorCode) throws Exception {
        
        ApiResponse<Void> errorResponse = ApiResponse.<Void>builder()
                .success(false)
                .message(message)
                .errorCode(errorCode)
                .timestamp(Instant.now())
                .build();
        
        // Should not throw exception when serializing/deserializing
        String json = objectMapper.writeValueAsString(errorResponse);
        JsonNode parsed = objectMapper.readTree(json);
        
        assertThat(parsed).isNotNull();
        assertThat(parsed.isObject()).isTrue();
    }

    /**
     * Test validation error responses include field errors.
     */
    @Property(tries = 50)
    void validationErrorResponseIncludesFieldErrors(
            @ForAll("fieldNames") String fieldName,
            @ForAll("errorMessages") String errorMessage) throws Exception {
        
        java.util.Map<String, String> fieldErrors = java.util.Map.of(fieldName, errorMessage);
        
        ApiResponse<java.util.Map<String, String>> validationError = ApiResponse.<java.util.Map<String, String>>builder()
                .success(false)
                .message("Validation failed")
                .errorCode("VALIDATION_ERROR")
                .data(fieldErrors)
                .timestamp(Instant.now())
                .build();
        
        String json = objectMapper.writeValueAsString(validationError);
        JsonNode jsonNode = objectMapper.readTree(json);
        
        assertThat(jsonNode.has("data"))
                .as("Validation error should have 'data' field with field errors")
                .isTrue();
        
        assertThat(jsonNode.get("data").has(fieldName))
                .as("Validation error data should contain the field name")
                .isTrue();
    }

    @Provide
    Arbitrary<String> errorMessages() {
        return Arbitraries.of(
                "Resource not found",
                "Invalid credentials",
                "Access denied",
                "Validation failed",
                "Internal server error",
                "Service unavailable",
                "Bad request"
        );
    }

    @Provide
    Arbitrary<String> errorCodes() {
        return Arbitraries.of(
                "RESOURCE_NOT_FOUND",
                "UNAUTHORIZED",
                "FORBIDDEN",
                "VALIDATION_ERROR",
                "INTERNAL_ERROR",
                "SERVICE_UNAVAILABLE",
                "BAD_REQUEST",
                "CONFLICT"
        );
    }

    @Provide
    Arbitrary<String> traceIds() {
        return Arbitraries.strings()
                .withCharRange('a', 'f')
                .withCharRange('0', '9')
                .ofLength(32);
    }

    @Provide
    Arbitrary<String> fieldNames() {
        return Arbitraries.of("email", "password", "username", "name", "phone", "address");
    }
}
