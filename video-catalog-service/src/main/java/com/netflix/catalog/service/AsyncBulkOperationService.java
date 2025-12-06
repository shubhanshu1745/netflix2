package com.netflix.catalog.service;

import com.netflix.catalog.dto.BulkOperationDto.VideoBulkRequest;
import com.netflix.catalog.dto.BulkOperationDto.BulkOperationProgress;
import com.netflix.catalog.dto.BulkOperationDto.BulkOperationResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.TimeUnit;

/**
 * Service for async bulk operations with progress tracking.
 * Processes items in batches and tracks progress in Redis.
 * Requirements: 8.5
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class AsyncBulkOperationService {

    private final RedisTemplate<String, String> redisTemplate;
    private final BulkOperationService bulkOperationService;

    private static final String PROGRESS_KEY_PREFIX = "bulk:progress:";
    private static final String STATUS_KEY_PREFIX = "bulk:status:";
    private static final String SUCCESS_KEY_PREFIX = "bulk:success:";
    private static final String FAILED_KEY_PREFIX = "bulk:failed:";

    /**
     * Start a bulk video operation asynchronously.
     */
    public BulkOperationResponse startBulkOperation(VideoBulkRequest request) {
        String operationId = UUID.randomUUID().toString();
        
        // Initialize progress tracking
        setProgress(operationId, 0, request.getVideoIds().size());
        setStatus(operationId, "IN_PROGRESS");
        setSuccessCount(operationId, 0);
        setFailedIds(operationId, new ArrayList<>());

        // Start async processing
        processVideosAsync(operationId, request);

        return BulkOperationResponse.builder()
                .operationId(operationId)
                .status("IN_PROGRESS")
                .totalItems(request.getVideoIds().size())
                .processedItems(0)
                .successCount(0)
                .failureCount(0)
                .startedAt(LocalDateTime.now())
                .build();
    }

    /**
     * Process videos asynchronously in batches.
     */
    @Async
    public void processVideosAsync(String operationId, VideoBulkRequest request) {
        List<String> videoIds = request.getVideoIds();
        int total = videoIds.size();
        int batchSize = 10;
        int processed = 0;
        int successCount = 0;
        List<String> failedIds = new ArrayList<>();

        try {
            for (int i = 0; i < total; i += batchSize) {
                // Check for cancellation
                if ("CANCELLED".equals(getStatus(operationId))) {
                    log.info("Bulk operation {} cancelled at {}/{}", operationId, processed, total);
                    return;
                }

                int end = Math.min(i + batchSize, total);
                List<String> batch = videoIds.subList(i, end);

                // Process batch
                for (String videoId : batch) {
                    try {
                        switch (request.getAction()) {
                            case "DELETE":
                                bulkOperationService.deleteVideo(videoId);
                                break;
                            case "ASSIGN_CATEGORY":
                                bulkOperationService.updateVideoCategory(videoId, request.getCategoryId());
                                break;
                            case "ACTIVATE":
                                bulkOperationService.activateVideo(videoId);
                                break;
                            case "DEACTIVATE":
                                bulkOperationService.deactivateVideo(videoId);
                                break;
                        }
                        successCount++;
                    } catch (Exception e) {
                        log.error("Failed to process video {}: {}", videoId, e.getMessage());
                        failedIds.add(videoId);
                    }
                    processed++;
                }

                // Update progress in Redis
                setProgress(operationId, processed, total);
                setSuccessCount(operationId, successCount);
                setFailedIds(operationId, failedIds);
            }

            setStatus(operationId, "COMPLETED");
            log.info("Bulk operation {} completed. Success: {}, Failed: {}", 
                    operationId, successCount, failedIds.size());

        } catch (Exception e) {
            setStatus(operationId, "FAILED");
            log.error("Bulk operation {} failed: {}", operationId, e.getMessage());
        }
    }

    /**
     * Get operation progress.
     */
    public BulkOperationProgress getProgress(String operationId) {
        String progress = redisTemplate.opsForValue().get(PROGRESS_KEY_PREFIX + operationId);
        String status = getStatus(operationId);

        if (progress == null) {
            return null;
        }

        String[] parts = progress.split("/");
        int processed = Integer.parseInt(parts[0]);
        int total = Integer.parseInt(parts[1]);
        int percentage = total > 0 ? (processed * 100) / total : 0;

        return BulkOperationProgress.builder()
                .operationId(operationId)
                .processedItems(processed)
                .totalItems(total)
                .progress(percentage)
                .status(status)
                .cancellable("IN_PROGRESS".equals(status))
                .build();
    }

    /**
     * Get full operation status.
     */
    public BulkOperationResponse getOperationStatus(String operationId) {
        String progress = redisTemplate.opsForValue().get(PROGRESS_KEY_PREFIX + operationId);
        String status = getStatus(operationId);

        if (progress == null) {
            return null;
        }

        String[] parts = progress.split("/");
        int processed = Integer.parseInt(parts[0]);
        int total = Integer.parseInt(parts[1]);
        int successCount = getSuccessCount(operationId);
        List<String> failedIds = getFailedIds(operationId);

        return BulkOperationResponse.builder()
                .operationId(operationId)
                .status(status)
                .totalItems(total)
                .processedItems(processed)
                .successCount(successCount)
                .failureCount(failedIds.size())
                .failedIds(failedIds)
                .build();
    }

    /**
     * Cancel an in-progress operation.
     */
    public boolean cancelOperation(String operationId) {
        String currentStatus = getStatus(operationId);
        if ("IN_PROGRESS".equals(currentStatus)) {
            setStatus(operationId, "CANCELLED");
            return true;
        }
        return false;
    }

    private void setProgress(String operationId, int processed, int total) {
        redisTemplate.opsForValue().set(
                PROGRESS_KEY_PREFIX + operationId,
                processed + "/" + total,
                1, TimeUnit.HOURS
        );
    }

    private void setStatus(String operationId, String status) {
        redisTemplate.opsForValue().set(
                STATUS_KEY_PREFIX + operationId,
                status,
                1, TimeUnit.HOURS
        );
    }

    private String getStatus(String operationId) {
        return redisTemplate.opsForValue().get(STATUS_KEY_PREFIX + operationId);
    }

    private void setSuccessCount(String operationId, int count) {
        redisTemplate.opsForValue().set(
                SUCCESS_KEY_PREFIX + operationId,
                String.valueOf(count),
                1, TimeUnit.HOURS
        );
    }

    private int getSuccessCount(String operationId) {
        String count = redisTemplate.opsForValue().get(SUCCESS_KEY_PREFIX + operationId);
        return count != null ? Integer.parseInt(count) : 0;
    }

    private void setFailedIds(String operationId, List<String> failedIds) {
        redisTemplate.opsForValue().set(
                FAILED_KEY_PREFIX + operationId,
                String.join(",", failedIds),
                1, TimeUnit.HOURS
        );
    }

    private List<String> getFailedIds(String operationId) {
        String failed = redisTemplate.opsForValue().get(FAILED_KEY_PREFIX + operationId);
        if (failed == null || failed.isEmpty()) {
            return new ArrayList<>();
        }
        return new ArrayList<>(List.of(failed.split(",")));
    }
}
