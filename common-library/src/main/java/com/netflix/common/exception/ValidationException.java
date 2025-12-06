package com.netflix.common.exception;

import java.util.Collections;
import java.util.Map;

/**
 * Exception thrown when validation fails for request data.
 */
public class ValidationException extends RuntimeException {
    
    private final Map<String, String> fieldErrors;

    public ValidationException(String message) {
        super(message);
        this.fieldErrors = Collections.emptyMap();
    }

    public ValidationException(String message, Map<String, String> fieldErrors) {
        super(message);
        this.fieldErrors = fieldErrors != null ? fieldErrors : Collections.emptyMap();
    }

    public Map<String, String> getFieldErrors() {
        return fieldErrors;
    }
}
