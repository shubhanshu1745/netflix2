package com.netflix.processing.controller;

import com.netflix.common.dto.ApiResponse;
import com.netflix.processing.dto.ProcessingDto;
import com.netflix.processing.service.ProcessingService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/api/v1/processing")
@RequiredArgsConstructor
public class ProcessingController {

    private final ProcessingService processingService;

    @PostMapping("/upload")
    @ResponseStatus(HttpStatus.ACCEPTED)
    public ApiResponse<ProcessingDto.ProcessingStatus> uploadVideo(@RequestParam("file") MultipartFile file) {
        try {
            return ApiResponse.success(processingService.uploadVideo(file), "Upload accepted for processing");
        } catch (Exception e) {
            return ApiResponse.error("Upload failed: " + e.getMessage());
        }
    }

    @GetMapping("/{videoId}/status")
    public ApiResponse<ProcessingDto.ProcessingStatus> getStatus(@PathVariable String videoId) {
        ProcessingDto.ProcessingStatus status = processingService.getStatus(videoId);
        if (status == null) {
            return ApiResponse.error("Processing job not found", "NOT_FOUND");
        }
        return ApiResponse.success(status, "Status retrieved");
    }
}
