package com.netflix.catalog.service;

import com.netflix.catalog.dto.BulkOperationDto;
import com.netflix.catalog.entity.Video;
import com.netflix.catalog.repository.VideoRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Service for handling bulk operations on videos and users.
 * Supports async processing with progress tracking and cancellation.
 * Requirements: 8.1, 8.2, 8.3, 8.4, 8.5
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class BulkOperationService {

    private final VideoRepository videoRepository;
    private final RedisTemplate<String, Object> redisTemplate;
    
    private static final String BULK_OP_PREFIX = "bulk:operation:";
    private static final int BATCH_SIZE = 50;
    
    // Track cancellation requests
    private final ConcurrentHashMap<String, Boolean> cancellationRequests = new ConcurrentHashMap<>();

    /**
     * Start a bulk video operation asynchronously.
     */
    public BulkOperationDto.BulkOperationResponse startVideoBulkOperation(BulkOperationDto.VideoBulkRequest request) {
        String operationId = UUID.randomUUID().toString();
        
        BulkOperationDto.BulkOperationResponse response = BulkOperationDto.BulkOperationResponse.builder()
                .operationId(operationId)
                .status("PENDING")
                .totalItems(request.getVideoIds().size())
                .processedItems(0)
                .successCount(0)
                .failureCount(0)
                .failedIds(new ArrayList<>())
                .startedAt(LocalDateTime.now())
                .build();
        
        // Store initial status in Redis
        saveOperationStatus(operationId, response);
        
        // Start async processing
        processVideoBulkOperationAsync(operationId, request);
        
        return response;
    }


    @Async
    protected void processVideoBulkOperationAsync(String operationId, BulkOperationDto.VideoBulkRequest request) {
        BulkOperationDto.BulkOperationResponse status = getOperationStatus(operationId);
        status.setStatus("IN_PROGRESS");
        saveOperationStatus(operationId, status);
        
        List<String> failedIds = new ArrayList<>();
        int successCount = 0;
        int processedCount = 0;
        
        try {
            List<String> videoIds = request.getVideoIds();
            
            for (int i = 0; i < videoIds.size(); i += BATCH_SIZE) {
                // Check for cancellation
                if (cancellationRequests.getOrDefault(operationId, false)) {
                    status.setStatus("CANCELLED");
                    break;
                }
                
                int end = Math.min(i + BATCH_SIZE, videoIds.size());
                List<String> batch = videoIds.subList(i, end);
                
                for (String videoId : batch) {
                    try {
                        processVideoAction(videoId, request.getAction(), request.getCategoryId());
                        successCount++;
                    } catch (Exception e) {
                        log.error("Failed to process video {}: {}", videoId, e.getMessage());
                        failedIds.add(videoId);
                    }
                    processedCount++;
                }
                
                // Update progress
                status.setProcessedItems(processedCount);
                status.setSuccessCount(successCount);
                status.setFailureCount(failedIds.size());
                status.setFailedIds(failedIds);
                saveOperationStatus(operationId, status);
            }
            
            if (!"CANCELLED".equals(status.getStatus())) {
                status.setStatus("COMPLETED");
            }
            
        } catch (Exception e) {
            log.error("Bulk operation {} failed: {}", operationId, e.getMessage());
            status.setStatus("FAILED");
            status.setError(e.getMessage());
        }
        
        status.setCompletedAt(LocalDateTime.now());
        status.setProcessedItems(processedCount);
        status.setSuccessCount(successCount);
        status.setFailureCount(failedIds.size());
        status.setFailedIds(failedIds);
        saveOperationStatus(operationId, status);
        
        // Clean up cancellation request
        cancellationRequests.remove(operationId);
        
        log.info("Bulk operation {} completed. Success: {}, Failed: {}", operationId, successCount, failedIds.size());
    }

    @Transactional
    protected void processVideoAction(String videoId, String action, String categoryId) {
        Video video = videoRepository.findById(videoId)
                .orElseThrow(() -> new RuntimeException("Video not found: " + videoId));
        
        switch (action.toUpperCase()) {
            case "DELETE" -> {
                video.setActive(false);
                videoRepository.save(video);
            }
            case "ACTIVATE" -> {
                video.setActive(true);
                videoRepository.save(video);
            }
            case "DEACTIVATE" -> {
                video.setActive(false);
                videoRepository.save(video);
            }
            case "ASSIGN_CATEGORY" -> {
                if (categoryId != null && video.getGenres() != null) {
                    if (!video.getGenres().contains(categoryId)) {
                        video.getGenres().add(categoryId);
                        videoRepository.save(video);
                    }
                }
            }
            default -> throw new IllegalArgumentException("Unknown action: " + action);
        }
    }

    /**
     * Delete a single video (used by AsyncBulkOperationService).
     */
    @Transactional
    public void deleteVideo(String videoId) {
        processVideoAction(videoId, "DELETE", null);
    }

    /**
     * Update video category (used by AsyncBulkOperationService).
     */
    @Transactional
    public void updateVideoCategory(String videoId, String categoryId) {
        processVideoAction(videoId, "ASSIGN_CATEGORY", categoryId);
    }

    /**
     * Activate a video (used by AsyncBulkOperationService).
     */
    @Transactional
    public void activateVideo(String videoId) {
        processVideoAction(videoId, "ACTIVATE", null);
    }

    /**
     * Deactivate a video (used by AsyncBulkOperationService).
     */
    @Transactional
    public void deactivateVideo(String videoId) {
        processVideoAction(videoId, "DEACTIVATE", null);
    }


    /**
     * Get operation status.
     */
    public BulkOperationDto.BulkOperationResponse getOperationStatus(String operationId) {
        String key = BULK_OP_PREFIX + operationId;
        Object status = redisTemplate.opsForValue().get(key);
        if (status instanceof BulkOperationDto.BulkOperationResponse) {
            return (BulkOperationDto.BulkOperationResponse) status;
        }
        return null;
    }

    /**
     * Get operation progress.
     */
    public BulkOperationDto.BulkOperationProgress getOperationProgress(String operationId) {
        BulkOperationDto.BulkOperationResponse status = getOperationStatus(operationId);
        if (status == null) {
            return null;
        }
        
        int progress = status.getTotalItems() > 0 
                ? (status.getProcessedItems() * 100) / status.getTotalItems() 
                : 0;
        
        return BulkOperationDto.BulkOperationProgress.builder()
                .operationId(operationId)
                .status(status.getStatus())
                .progress(progress)
                .processedItems(status.getProcessedItems())
                .totalItems(status.getTotalItems())
                .cancellable("IN_PROGRESS".equals(status.getStatus()) || "PENDING".equals(status.getStatus()))
                .build();
    }

    /**
     * Cancel an in-progress operation.
     */
    public boolean cancelOperation(String operationId) {
        BulkOperationDto.BulkOperationResponse status = getOperationStatus(operationId);
        if (status == null) {
            return false;
        }
        
        if ("IN_PROGRESS".equals(status.getStatus()) || "PENDING".equals(status.getStatus())) {
            cancellationRequests.put(operationId, true);
            log.info("Cancellation requested for operation {}", operationId);
            return true;
        }
        
        return false;
    }

    private void saveOperationStatus(String operationId, BulkOperationDto.BulkOperationResponse status) {
        String key = BULK_OP_PREFIX + operationId;
        redisTemplate.opsForValue().set(key, status, Duration.ofHours(24));
    }
}
