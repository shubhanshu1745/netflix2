package com.netflix.catalog.controller;

import com.netflix.catalog.dto.BulkOperationDto;
import com.netflix.catalog.service.BulkOperationService;
import com.netflix.common.dto.ApiResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

/**
 * Controller for bulk operations on videos and users.
 * 
 * Endpoints:
 * - POST /api/v1/admin/bulk/videos - Start bulk video operation
 * - POST /api/v1/admin/bulk/users - Start bulk user operation
 * - GET /api/v1/admin/bulk/{operationId}/status - Get operation status
 * - GET /api/v1/admin/bulk/{operationId}/progress - Get operation progress
 * - POST /api/v1/admin/bulk/{operationId}/cancel - Cancel operation
 * 
 * Requirements: 8.1, 8.2, 8.3, 8.4, 8.5
 */
@RestController
@RequestMapping("/api/v1/admin/bulk")
@RequiredArgsConstructor
@Slf4j
public class BulkOperationController {

    private final BulkOperationService bulkOperationService;

    /**
     * Start a bulk video operation.
     * Supported actions: DELETE, ACTIVATE, DEACTIVATE, ASSIGN_CATEGORY
     */
    @PostMapping("/videos")
    @ResponseStatus(HttpStatus.ACCEPTED)
    public ApiResponse<BulkOperationDto.BulkOperationResponse> startVideoBulkOperation(
            @RequestBody BulkOperationDto.VideoBulkRequest request) {
        log.info("Starting bulk video operation: {} on {} videos", request.getAction(), request.getVideoIds().size());
        return ApiResponse.success(
                bulkOperationService.startVideoBulkOperation(request),
                "Bulk operation started"
        );
    }

    /**
     * Get operation status.
     */
    @GetMapping("/{operationId}/status")
    public ApiResponse<BulkOperationDto.BulkOperationResponse> getOperationStatus(
            @PathVariable String operationId) {
        BulkOperationDto.BulkOperationResponse status = bulkOperationService.getOperationStatus(operationId);
        if (status == null) {
            return ApiResponse.error("Operation not found", "NOT_FOUND");
        }
        return ApiResponse.success(status, "Operation status retrieved");
    }

    /**
     * Get operation progress.
     */
    @GetMapping("/{operationId}/progress")
    public ApiResponse<BulkOperationDto.BulkOperationProgress> getOperationProgress(
            @PathVariable String operationId) {
        BulkOperationDto.BulkOperationProgress progress = bulkOperationService.getOperationProgress(operationId);
        if (progress == null) {
            return ApiResponse.error("Operation not found", "NOT_FOUND");
        }
        return ApiResponse.success(progress, "Operation progress retrieved");
    }

    /**
     * Cancel an in-progress operation.
     */
    @PostMapping("/{operationId}/cancel")
    public ApiResponse<Void> cancelOperation(@PathVariable String operationId) {
        log.info("Cancellation requested for operation: {}", operationId);
        boolean cancelled = bulkOperationService.cancelOperation(operationId);
        if (cancelled) {
            return ApiResponse.success(null, "Cancellation requested");
        }
        return ApiResponse.error("Cannot cancel operation - not in progress", "INVALID_STATE");
    }
}
