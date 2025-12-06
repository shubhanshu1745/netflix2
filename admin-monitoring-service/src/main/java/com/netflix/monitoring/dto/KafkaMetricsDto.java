package com.netflix.monitoring.dto;

import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import lombok.Builder;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class KafkaMetricsDto {
    private boolean healthy;
    private String status;
    private int brokers;
    private int topicCount;
    private long totalMessages;
    private int partitions;
    private long consumerLag;
}
