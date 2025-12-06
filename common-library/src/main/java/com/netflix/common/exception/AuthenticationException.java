package com.netflix.common.exception;

/**
 * Exception thrown when authentication fails.
 */
public class AuthenticationException extends RuntimeException {
    
    private final String errorCode;

    public AuthenticationException(String message) {
        super(message);
        this.errorCode = "UNAUTHORIZED";
    }

    public AuthenticationException(String message, String errorCode) {
        super(message);
        this.errorCode = errorCode;
    }

    public String getErrorCode() {
        return errorCode;
    }
}
