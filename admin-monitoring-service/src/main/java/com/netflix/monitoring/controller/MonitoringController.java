package com.netflix.monitoring.controller;

import com.netflix.monitoring.dto.SystemMetricsDto;
import com.netflix.monitoring.service.MonitoringService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@Slf4j
@RestController
@RequestMapping("/api/v1/admin/monitoring")
@RequiredArgsConstructor
// CORS is handled at the API Gateway level - removed @CrossOrigin annotation
public class MonitoringController {

    private final MonitoringService monitoringService;

    @GetMapping("/system-metrics")
    public ResponseEntity<SystemMetricsDto> getSystemMetrics() {
        log.info("Fetching system metrics");
        SystemMetricsDto metrics = monitoringService.getSystemMetrics();
        return ResponseEntity.ok(metrics);
    }

    @GetMapping("/health")
    public ResponseEntity<String> health() {
        return ResponseEntity.ok("Monitoring service is healthy");
    }

    @GetMapping("/status")
    public ResponseEntity<String> status() {
        return ResponseEntity.ok("Admin Monitoring Service is running on port 8091");
    }
}
