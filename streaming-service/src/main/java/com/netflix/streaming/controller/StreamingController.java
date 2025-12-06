package com.netflix.streaming.controller;

import com.netflix.common.dto.ApiResponse;
import com.netflix.streaming.dto.StreamingDto;
import com.netflix.streaming.entity.StreamSession;
import com.netflix.streaming.service.StreamingService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/stream")
@RequiredArgsConstructor
public class StreamingController {

    private final StreamingService streamingService;

    @GetMapping("/{videoId}/manifest")
    public ApiResponse<StreamingDto.ManifestResponse> getManifest(
            @PathVariable String videoId,
            @RequestHeader(value = "X-Subscription-Tier", defaultValue = "FREE") String tier) {
        return ApiResponse.success(streamingService.getManifest(videoId, tier), "Manifest retrieved");
    }

    @PostMapping("/session")
    @ResponseStatus(HttpStatus.CREATED)
    public ApiResponse<StreamSession> createSession(
            @RequestHeader("X-User-Id") String userId,
            @RequestBody StreamingDto.CreateSessionRequest request) {
        return ApiResponse.success(streamingService.createSession(userId, request), "Session created");
    }

    @PutMapping("/session/{sessionId}")
    public ApiResponse<StreamSession> updateSession(
            @PathVariable String sessionId,
            @RequestBody StreamingDto.UpdateSessionRequest request) {
        return ApiResponse.success(streamingService.updateSession(sessionId, request), "Session updated");
    }

    @GetMapping("/session/{sessionId}")
    public ApiResponse<StreamSession> getSession(@PathVariable String sessionId) {
        return ApiResponse.success(streamingService.getSession(sessionId), "Session retrieved");
    }

    @GetMapping("/resume/{videoId}")
    public ApiResponse<StreamSession> getResumePoint(
            @PathVariable String videoId,
            @RequestHeader("X-User-Id") String userId) {
        return ApiResponse.success(streamingService.getOrCreateSession(userId, videoId), "Resume point");
    }
    
    @DeleteMapping("/session/{sessionId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void endSession(@PathVariable String sessionId) {
        streamingService.endSession(sessionId);
    }
}
