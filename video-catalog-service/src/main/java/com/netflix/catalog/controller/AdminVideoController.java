package com.netflix.catalog.controller;

import com.netflix.catalog.dto.AdminVideoDto;
import com.netflix.catalog.dto.VideoUploadDto;
import com.netflix.catalog.service.AdminVideoService;
import com.netflix.catalog.service.VideoUploadService;
import com.netflix.common.dto.ApiResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;

/**
 * Admin Video Controller - Provides CRUD operations for video management.
 * 
 * Endpoints:
 * - GET /api/v1/admin/videos - List all videos with pagination
 * - POST /api/v1/admin/videos - Create new video
 * - GET /api/v1/admin/videos/{id} - Get video by ID
 * - PUT /api/v1/admin/videos/{id} - Update video metadata
 * - DELETE /api/v1/admin/videos/{id} - Delete video (soft delete)
 * 
 * Requirements: 2.1, 2.5, 2.6
 */
@RestController
@RequestMapping("/api/v1/admin/videos")
@RequiredArgsConstructor
@Slf4j
public class AdminVideoController {

    private final AdminVideoService adminVideoService;
    private final VideoUploadService videoUploadService;

    /**
     * List all videos with pagination, sorting, and filtering.
     * Supports filtering by status (ACTIVE, INACTIVE, PROCESSING), category, type, and date range.
     * Supports full-text search on title and description.
     */
    @GetMapping
    public ApiResponse<AdminVideoDto.VideoListResponse> listVideos(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(defaultValue = "createdAt") String sortBy,
            @RequestParam(defaultValue = "desc") String sortDir,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) String category,
            @RequestParam(required = false) String type,
            @RequestParam(required = false) String search) {
        
        AdminVideoDto.VideoFilter filter = AdminVideoDto.VideoFilter.builder()
                .status(status)
                .category(category)
                .type(type)
                .searchQuery(search)
                .build();
        
        log.info("Admin listing videos - page: {}, size: {}, filter: {}", page, size, filter);
        return ApiResponse.success(
                adminVideoService.listVideos(page, size, sortBy, sortDir, filter),
                "Videos retrieved successfully"
        );
    }


    /**
     * Create a new video with metadata.
     */
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ApiResponse<AdminVideoDto.VideoResponse> createVideo(
            @RequestBody AdminVideoDto.CreateRequest request) {
        log.info("Admin creating video: {}", request.getTitle());
        return ApiResponse.success(
                adminVideoService.createVideo(request),
                "Video created successfully"
        );
    }

    /**
     * Get video by ID (includes inactive videos for admin).
     */
    @GetMapping("/{id}")
    public ApiResponse<AdminVideoDto.VideoResponse> getVideo(@PathVariable String id) {
        log.info("Admin getting video: {}", id);
        return ApiResponse.success(
                adminVideoService.getVideo(id),
                "Video retrieved successfully"
        );
    }

    /**
     * Update video metadata.
     */
    @PutMapping("/{id}")
    public ApiResponse<AdminVideoDto.VideoResponse> updateVideo(
            @PathVariable String id,
            @RequestBody AdminVideoDto.UpdateRequest request) {
        log.info("Admin updating video: {}", id);
        return ApiResponse.success(
                adminVideoService.updateVideo(id, request),
                "Video updated successfully"
        );
    }

    /**
     * Delete video (soft delete - sets active to false).
     */
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteVideo(@PathVariable String id) {
        log.info("Admin deleting video: {}", id);
        adminVideoService.deleteVideo(id);
    }

    /**
     * Hard delete video (permanently removes from database).
     * Use with caution - this action cannot be undone.
     */
    @DeleteMapping("/{id}/permanent")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void hardDeleteVideo(@PathVariable String id) {
        log.info("Admin hard deleting video: {}", id);
        adminVideoService.hardDeleteVideo(id);
    }

    /**
     * Update video processing status.
     */
    @PutMapping("/{id}/status")
    public ApiResponse<AdminVideoDto.VideoResponse> updateProcessingStatus(
            @PathVariable String id,
            @RequestParam String status) {
        log.info("Admin updating processing status for video {}: {}", id, status);
        return ApiResponse.success(
                adminVideoService.updateProcessingStatus(id, status),
                "Processing status updated successfully"
        );
    }

    /**
     * Upload video with file and metadata.
     * Accepts multipart form data with video file, thumbnail, and metadata.
     * Requirements: 2.2, 2.3
     */
    @PostMapping(value = "/upload", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @ResponseStatus(HttpStatus.CREATED)
    public ApiResponse<VideoUploadDto.UploadResponse> uploadVideo(
            @RequestPart("metadata") VideoUploadDto.UploadRequest metadata,
            @RequestPart("video") MultipartFile videoFile,
            @RequestPart(value = "thumbnail", required = false) MultipartFile thumbnailFile) throws IOException {
        log.info("Admin uploading video: {}", metadata.getTitle());
        return ApiResponse.success(
                videoUploadService.uploadVideo(metadata, videoFile, thumbnailFile),
                "Video upload initiated successfully"
        );
    }

    /**
     * Get video processing status.
     * Requirements: 2.4
     */
    @GetMapping("/{id}/processing-status")
    public ApiResponse<VideoUploadDto.ProcessingStatus> getProcessingStatus(@PathVariable String id) {
        log.info("Getting processing status for video: {}", id);
        return ApiResponse.success(
                videoUploadService.getProcessingStatus(id),
                "Processing status retrieved successfully"
        );
    }
}
