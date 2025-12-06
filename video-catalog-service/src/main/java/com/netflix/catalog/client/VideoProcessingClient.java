package com.netflix.catalog.client;

import com.netflix.catalog.dto.VideoUploadDto;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.FileSystemResource;
import org.springframework.http.*;
import org.springframework.stereotype.Component;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.client.RestTemplate;

import java.io.File;
import java.util.Map;

/**
 * Client for communicating with the Video Processing Service.
 * Handles sending videos for processing and receiving callbacks.
 * Requirements: 2.3
 */
@Component
@RequiredArgsConstructor
@Slf4j
public class VideoProcessingClient {

    private final RestTemplate restTemplate;

    @Value("${video.processing.service.url:http://video-processing-service:8086}")
    private String processingServiceUrl;

    /**
     * Send video file to processing service for transcoding.
     */
    public ProcessingResponse sendForProcessing(String videoId, File videoFile) {
        try {
            String url = processingServiceUrl + "/api/v1/processing/upload";
            
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.MULTIPART_FORM_DATA);
            
            MultiValueMap<String, Object> body = new LinkedMultiValueMap<>();
            body.add("file", new FileSystemResource(videoFile));
            body.add("videoId", videoId);
            
            HttpEntity<MultiValueMap<String, Object>> requestEntity = new HttpEntity<>(body, headers);
            
            ResponseEntity<Map> response = restTemplate.exchange(
                    url,
                    HttpMethod.POST,
                    requestEntity,
                    Map.class
            );
            
            if (response.getStatusCode().is2xxSuccessful() && response.getBody() != null) {
                Map<String, Object> responseBody = response.getBody();
                Map<String, Object> data = (Map<String, Object>) responseBody.get("data");
                
                return ProcessingResponse.builder()
                        .success(true)
                        .processingId((String) data.get("id"))
                        .status((String) data.get("status"))
                        .build();
            }
            
            return ProcessingResponse.builder()
                    .success(false)
                    .error("Failed to send video for processing")
                    .build();
                    
        } catch (Exception e) {
            log.error("Error sending video {} for processing: {}", videoId, e.getMessage());
            return ProcessingResponse.builder()
                    .success(false)
                    .error(e.getMessage())
                    .build();
        }
    }


    /**
     * Get processing status from processing service.
     */
    public ProcessingStatusResponse getProcessingStatus(String videoId) {
        try {
            String url = processingServiceUrl + "/api/v1/processing/" + videoId + "/status";
            
            ResponseEntity<Map> response = restTemplate.getForEntity(url, Map.class);
            
            if (response.getStatusCode().is2xxSuccessful() && response.getBody() != null) {
                Map<String, Object> responseBody = response.getBody();
                Map<String, Object> data = (Map<String, Object>) responseBody.get("data");
                
                if (data != null) {
                    return ProcessingStatusResponse.builder()
                            .success(true)
                            .status((String) data.get("status"))
                            .progress(data.get("progress") != null ? ((Number) data.get("progress")).intValue() : 0)
                            .hlsUrl((String) data.get("hlsUrl"))
                            .errorMessage((String) data.get("errorMessage"))
                            .build();
                }
            }
            
            return ProcessingStatusResponse.builder()
                    .success(false)
                    .error("Failed to get processing status")
                    .build();
                    
        } catch (Exception e) {
            log.error("Error getting processing status for video {}: {}", videoId, e.getMessage());
            return ProcessingStatusResponse.builder()
                    .success(false)
                    .error(e.getMessage())
                    .build();
        }
    }

    @lombok.Data
    @lombok.Builder
    @lombok.AllArgsConstructor
    @lombok.NoArgsConstructor
    public static class ProcessingResponse {
        private boolean success;
        private String processingId;
        private String status;
        private String error;
    }

    @lombok.Data
    @lombok.Builder
    @lombok.AllArgsConstructor
    @lombok.NoArgsConstructor
    public static class ProcessingStatusResponse {
        private boolean success;
        private String status;
        private Integer progress;
        private String hlsUrl;
        private String errorMessage;
        private String error;
    }
}
