package com.netflix.processing.service;

import com.netflix.processing.dto.ProcessingDto;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

@Service
@RequiredArgsConstructor
@Slf4j
public class ProcessingService {

    private static final String UPLOAD_TOPIC = "video.upload.events";
    private static final String PROCESSED_TOPIC = "video.processed.events";

    private final MinioService minioService;
    private final TranscodingService transcodingService;
    private final KafkaTemplate<String, Object> kafkaTemplate;

    private final Map<String, ProcessingDto.ProcessingStatus> processingJobs = new ConcurrentHashMap<>();

    public ProcessingDto.ProcessingStatus uploadVideo(MultipartFile file) throws Exception {
        String videoId = UUID.randomUUID().toString();
        String rawFileUrl = minioService.uploadRawVideo(file);

        ProcessingDto.ProcessingStatus status = ProcessingDto.ProcessingStatus.builder()
                .id(UUID.randomUUID().toString())
                .videoId(videoId)
                .status("PENDING")
                .progress(0)
                .createdAt(Instant.now())
                .build();
        processingJobs.put(videoId, status);

        // Publish upload event
        ProcessingDto.VideoUploadedEvent event = ProcessingDto.VideoUploadedEvent.builder()
                .videoId(videoId)
                .rawFileUrl(rawFileUrl)
                .fileName(file.getOriginalFilename())
                .timestamp(Instant.now())
                .build();
        kafkaTemplate.send(UPLOAD_TOPIC, videoId, event);
        log.info("Published upload event for video: {}", videoId);

        return status;
    }

    @KafkaListener(topics = UPLOAD_TOPIC, groupId = "video-processing-group")
    public void processUploadEvent(ProcessingDto.VideoUploadedEvent event) {
        String videoId = event.getVideoId();
        log.info("Received upload event for video: {}", videoId);

        ProcessingDto.ProcessingStatus status = processingJobs.get(videoId);
        if (status == null) {
            status = ProcessingDto.ProcessingStatus.builder()
                    .id(UUID.randomUUID().toString())
                    .videoId(videoId)
                    .createdAt(Instant.now())
                    .build();
            processingJobs.put(videoId, status);
        }

        try {
            status.setStatus("PROCESSING");
            status.setProgress(10);

            // Transcode video
            transcodingService.transcodeVideo(videoId, event.getRawFileUrl());
            status.setProgress(70);

            // Generate thumbnails
            List<String> thumbnailUrls = transcodingService.generateThumbnails(videoId);
            status.setProgress(90);

            // Complete
            String hlsUrl = minioService.getHlsUrl(videoId);
            status.setHlsUrl(hlsUrl);
            status.setThumbnailUrls(thumbnailUrls);
            status.setStatus("COMPLETED");
            status.setProgress(100);
            status.setCompletedAt(Instant.now());

            // Publish processed event
            ProcessingDto.VideoProcessedEvent processedEvent = ProcessingDto.VideoProcessedEvent.builder()
                    .videoId(videoId)
                    .hlsUrl(hlsUrl)
                    .thumbnailUrls(thumbnailUrls)
                    .qualities(transcodingService.getQualities())
                    .timestamp(Instant.now())
                    .build();
            kafkaTemplate.send(PROCESSED_TOPIC, videoId, processedEvent);
            log.info("Video processing completed: {}", videoId);

        } catch (Exception e) {
            log.error("Processing failed for video: {}", videoId, e);
            status.setStatus("FAILED");
            status.setErrorMessage(e.getMessage());
        }
    }

    public ProcessingDto.ProcessingStatus getStatus(String videoId) {
        return processingJobs.get(videoId);
    }
}
