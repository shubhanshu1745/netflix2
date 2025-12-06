package com.netflix.monitoring.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import com.fasterxml.jackson.annotation.JsonFormat;
import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class SystemMetricsDto {
    private String timestamp;
    private DatabaseMetricsDto database;
    private CacheMetricsDto cache;
    private KafkaMetricsDto kafka;
    private ElasticsearchMetricsDto elasticsearch;
    private JavaProcessMetricsDto javaProcess;
    private ServiceHealthDto serviceHealth;
    private SystemResourcesDto systemResources;
}
