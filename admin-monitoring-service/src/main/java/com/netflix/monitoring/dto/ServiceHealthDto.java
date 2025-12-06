package com.netflix.monitoring.dto;

import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import lombok.Builder;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ServiceHealthDto {
    private int totalServices;
    private int healthyServices;
    private int unhealthyServices;
}
