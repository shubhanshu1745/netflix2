package com.netflix.monitoring.dto;

import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import lombok.Builder;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ElasticsearchMetricsDto {
    private boolean healthy;
    private String status;
    private long documentCount;
    private long indexSizeMB;
    private double cpuUsagePercent;
    private int shards;
    private int replicas;
}
