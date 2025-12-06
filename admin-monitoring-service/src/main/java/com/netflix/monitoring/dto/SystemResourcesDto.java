package com.netflix.monitoring.dto;

import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import lombok.Builder;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class SystemResourcesDto {
    private double cpuUsagePercent;
    private double memoryUsagePercent;
    private long diskFreeGB;
    private long diskTotalGB;
    private int networkConnections;
}
