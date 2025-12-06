package com.netflix.ai.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AiResponse {
    private boolean success;
    private String type;
    private Object result;
    private String message;
    private long processingTimeMs;
}
