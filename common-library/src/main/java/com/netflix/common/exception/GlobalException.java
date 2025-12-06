package com.netflix.common.exception;

import lombok.Data;

@Data
public class GlobalException extends RuntimeException {
    private int status;

    public GlobalException(String message, int status) {
        super(message);
        this.status = status;
    }
}
