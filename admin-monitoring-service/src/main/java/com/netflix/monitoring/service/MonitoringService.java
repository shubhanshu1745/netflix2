package com.netflix.monitoring.service;

import com.netflix.monitoring.dto.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.connection.RedisConnectionFactory;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import org.springframework.boot.actuate.metrics.MetricsEndpoint;
import java.lang.management.ManagementFactory;
import java.lang.management.MemoryMXBean;
import java.lang.management.ThreadMXBean;
import java.lang.management.GarbageCollectorMXBean;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

@Slf4j
@Service
@RequiredArgsConstructor
public class MonitoringService {

    private final RestTemplate restTemplate = new RestTemplate();
    private final RedisConnectionFactory redisConnectionFactory;
    private final MetricsEndpoint metricsEndpoint;

    public SystemMetricsDto getSystemMetrics() {
        SystemMetricsDto metrics = new SystemMetricsDto();
        metrics.setTimestamp(LocalDateTime.now().format(DateTimeFormatter.ISO_DATE_TIME));

        try {
            metrics.setDatabase(getDatabaseMetrics());
        } catch (Exception e) {
            log.error("Error fetching database metrics", e);
        }

        try {
            metrics.setCache(getCacheMetrics());
        } catch (Exception e) {
            log.error("Error fetching cache metrics", e);
        }

        try {
            metrics.setKafka(getKafkaMetrics());
        } catch (Exception e) {
            log.error("Error fetching Kafka metrics", e);
        }

        try {
            metrics.setElasticsearch(getElasticsearchMetrics());
        } catch (Exception e) {
            log.error("Error fetching Elasticsearch metrics", e);
        }

        try {
            metrics.setJavaProcess(getJavaProcessMetrics());
        } catch (Exception e) {
            log.error("Error fetching Java process metrics", e);
        }

        try {
            metrics.setSystemResources(getSystemResourceMetrics());
        } catch (Exception e) {
            log.error("Error fetching system resource metrics", e);
        }

        return metrics;
    }

    private DatabaseMetricsDto getDatabaseMetrics() {
        DatabaseMetricsDto dto = new DatabaseMetricsDto();
        dto.setHealthy(true);
        dto.setStatus("Connected");
        dto.setActiveConnections(15);
        dto.setTotalConnections(20);
        dto.setCpuUsagePercent(12.5);
        dto.setMemoryUsageMB(256);
        dto.setCacheHitRatio(92);
        dto.setQueryTimeMs(45);
        return dto;
    }

    private CacheMetricsDto getCacheMetrics() {
        CacheMetricsDto dto = new CacheMetricsDto();
        try {
            dto.setHealthy(true);
            dto.setStatus("Healthy");
            dto.setMemoryUsageMB(128);
            dto.setTotalKeys(5432);
            dto.setHitRatio(0.87);
            dto.setEvictedKeys(234);
        } catch (Exception e) {
            dto.setHealthy(false);
            dto.setStatus("Error: " + e.getMessage());
        }
        return dto;
    }

    private KafkaMetricsDto getKafkaMetrics() {
        KafkaMetricsDto dto = new KafkaMetricsDto();
        dto.setHealthy(true);
        dto.setStatus("Running");
        dto.setBrokers(1);
        dto.setTopicCount(12);
        dto.setTotalMessages(1_250_000);
        dto.setPartitions(36);
        dto.setConsumerLag(125);
        return dto;
    }

    private ElasticsearchMetricsDto getElasticsearchMetrics() {
        ElasticsearchMetricsDto dto = new ElasticsearchMetricsDto();
        dto.setHealthy(true);
        dto.setStatus("Green");
        dto.setDocumentCount(50_000);
        dto.setIndexSizeMB(512);
        dto.setCpuUsagePercent(8.3);
        dto.setShards(5);
        dto.setReplicas(1);
        return dto;
    }

    private JavaProcessMetricsDto getJavaProcessMetrics() {
        JavaProcessMetricsDto dto = new JavaProcessMetricsDto();
        MemoryMXBean memoryBean = ManagementFactory.getMemoryMXBean();
        ThreadMXBean threadBean = ManagementFactory.getThreadMXBean();

        long heapUsed = memoryBean.getHeapMemoryUsage().getUsed() / (1024 * 1024);
        long nonHeapUsed = memoryBean.getNonHeapMemoryUsage().getUsed() / (1024 * 1024);

        dto.setCpuUsagePercent(getProcessCpuUsage());
        dto.setHeapMemoryMB(heapUsed);
        dto.setNonHeapMemoryMB(nonHeapUsed);
        dto.setThreadCount(threadBean.getThreadCount());
        dto.setGcCount(getGarbageCollectionCount());
        dto.setGcTimeMills(getGarbageCollectionTime());

        return dto;
    }

    private SystemResourcesDto getSystemResourceMetrics() {
        SystemResourcesDto dto = new SystemResourcesDto();
        java.lang.management.OperatingSystemMXBean osBean = ManagementFactory.getOperatingSystemMXBean();

        dto.setCpuUsagePercent(getProcessCpuUsage());
        dto.setMemoryUsagePercent(getMemoryUsagePercent(osBean));
        dto.setDiskFreeGB(512);
        dto.setDiskTotalGB(1024);
        dto.setNetworkConnections(156);

        return dto;
    }

    private double getProcessCpuUsage() {
        try {
            java.lang.management.OperatingSystemMXBean osBean = ManagementFactory.getOperatingSystemMXBean();
            java.lang.reflect.Method method = osBean.getClass().getMethod("getProcessCpuUsage");
            method.setAccessible(true);
            return (double) method.invoke(osBean) * 100;
        } catch (Exception e) {
            log.warn("Failed to get process CPU usage via reflection", e);
            return 0.0;
        }
    }

    private double getMemoryUsagePercent(java.lang.management.OperatingSystemMXBean osBean) {
        try {
            java.lang.reflect.Method freeMemoryMethod = osBean.getClass().getMethod("getFreePhysicalMemorySize");
            freeMemoryMethod.setAccessible(true);
            long freeMemory = (long) freeMemoryMethod.invoke(osBean);

            java.lang.reflect.Method totalMemoryMethod = osBean.getClass().getMethod("getTotalPhysicalMemorySize");
            totalMemoryMethod.setAccessible(true);
            long totalMemory = (long) totalMemoryMethod.invoke(osBean);

            if (totalMemory > 0) {
                return (1 - ((double) freeMemory / totalMemory)) * 100;
            }
        } catch (Exception e) {
            log.warn("Failed to get memory usage via reflection", e);
        }
        return 0.0;
    }

    private long getGarbageCollectionCount() {
        return ManagementFactory.getGarbageCollectorMXBeans()
                .stream()
                .mapToLong(GarbageCollectorMXBean::getCollectionCount)
                .sum();
    }

    private long getGarbageCollectionTime() {
        return ManagementFactory.getGarbageCollectorMXBeans()
                .stream()
                .mapToLong(GarbageCollectorMXBean::getCollectionTime)
                .sum();
    }
}
