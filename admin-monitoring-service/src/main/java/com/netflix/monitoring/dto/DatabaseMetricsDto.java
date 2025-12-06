package com.netflix.monitoring.dto;

import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import lombok.Builder;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class DatabaseMetricsDto {
    private boolean healthy;
    private String status;
    private int activeConnections;
    private int totalConnections;
    private double cpuUsagePercent;
    private long memoryUsageMB;
    private double cacheHitRatio;
    private long queryTimeMs;
}
