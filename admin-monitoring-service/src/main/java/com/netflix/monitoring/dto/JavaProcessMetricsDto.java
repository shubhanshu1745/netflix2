package com.netflix.monitoring.dto;

import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import lombok.Builder;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class JavaProcessMetricsDto {
    private double cpuUsagePercent;
    private long heapMemoryMB;
    private long nonHeapMemoryMB;
    private int threadCount;
    private long gcCount;
    private long gcTimeMills;
}
