package com.netflix.auth.config;

import com.netflix.common.dto.ApiResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
@Slf4j
public class GlobalExceptionHandler {

    @ExceptionHandler(RuntimeException.class)
    public ResponseEntity<ApiResponse<String>> handleRuntimeException(RuntimeException ex) {
        log.error("Runtime exception: {}", ex.getMessage());
        
        HttpStatus status = HttpStatus.BAD_REQUEST;
        String errorCode = "AUTH_ERROR";
        
        if (ex.getMessage().contains("not found")) {
            status = HttpStatus.NOT_FOUND;
            errorCode = "USER_NOT_FOUND";
        } else if (ex.getMessage().contains("already exists")) {
            status = HttpStatus.CONFLICT;
            errorCode = "USER_EXISTS";
        } else if (ex.getMessage().contains("Invalid")) {
            status = HttpStatus.UNAUTHORIZED;
            errorCode = "INVALID_CREDENTIALS";
        }
        
        return ResponseEntity.status(status)
                .body(ApiResponse.error(ex.getMessage(), errorCode));
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ApiResponse<String>> handleException(Exception ex) {
        log.error("Unexpected exception: ", ex);
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(ApiResponse.error("An unexpected error occurred", "SERVER_ERROR"));
    }
}
