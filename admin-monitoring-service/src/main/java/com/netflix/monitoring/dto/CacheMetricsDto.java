package com.netflix.monitoring.dto;

import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import lombok.Builder;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CacheMetricsDto {
    private boolean healthy;
    private String status;
    private long memoryUsageMB;
    private long totalKeys;
    private double hitRatio;
    private long evictedKeys;
}
