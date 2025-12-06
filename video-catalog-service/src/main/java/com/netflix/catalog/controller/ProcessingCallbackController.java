package com.netflix.catalog.controller;

import com.netflix.catalog.service.VideoProcessingJobService;
import com.netflix.common.dto.ApiResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

/**
 * Controller for receiving callbacks from the Video Processing Service.
 * Handles processing completion and failure notifications.
 * Requirements: 2.4
 */
@RestController
@RequestMapping("/api/v1/admin/videos/processing-callback")
@RequiredArgsConstructor
@Slf4j
public class ProcessingCallbackController {

    private final VideoProcessingJobService processingJobService;

    /**
     * Callback for processing completion.
     */
    @PostMapping("/{videoId}/complete")
    public ApiResponse<Void> onProcessingComplete(
            @PathVariable String videoId,
            @RequestParam String hlsUrl) {
        log.info("Received processing completion callback for video {}", videoId);
        processingJobService.handleCompletion(videoId, hlsUrl);
        return ApiResponse.success(null, "Processing completion acknowledged");
    }

    /**
     * Callback for processing failure.
     */
    @PostMapping("/{videoId}/failed")
    public ApiResponse<Void> onProcessingFailed(
            @PathVariable String videoId,
            @RequestParam String error) {
        log.info("Received processing failure callback for video {}: {}", videoId, error);
        processingJobService.handleFailure(videoId, error);
        return ApiResponse.success(null, "Processing failure acknowledged");
    }

    /**
     * Callback for processing progress update.
     */
    @PostMapping("/{videoId}/progress")
    public ApiResponse<Void> onProgressUpdate(
            @PathVariable String videoId,
            @RequestParam int progress,
            @RequestParam String status) {
        log.info("Received progress update for video {}: {}% - {}", videoId, progress, status);
        // Could update progress in database if needed
        return ApiResponse.success(null, "Progress update acknowledged");
    }
}
