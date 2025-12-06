package com.netflix.catalog.service;

import com.netflix.catalog.client.VideoProcessingClient;
import com.netflix.catalog.dto.VideoUploadDto;
import com.netflix.catalog.entity.Video;
import com.netflix.catalog.entity.VideoProcessingJob;
import com.netflix.catalog.repository.VideoProcessingJobRepository;
import com.netflix.catalog.repository.VideoRepository;
import com.netflix.common.exception.ResourceNotFoundException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.File;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/**
 * Service for managing video processing jobs.
 * Tracks processing status and handles completion/failure callbacks.
 * Requirements: 2.4
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class VideoProcessingJobService {

    private final VideoProcessingJobRepository processingJobRepository;
    private final VideoRepository videoRepository;
    private final VideoProcessingClient processingClient;

    /**
     * Create a new processing job for a video.
     */
    @Transactional
    public VideoProcessingJob createJob(String videoId, String sourceFilePath) {
        VideoProcessingJob job = VideoProcessingJob.builder()
                .videoId(videoId)
                .sourceFilePath(sourceFilePath)
                .status("PENDING")
                .progress(0)
                .build();
        
        VideoProcessingJob saved = processingJobRepository.save(job);
        log.info("Created processing job {} for video {}", saved.getId(), videoId);
        return saved;
    }

    /**
     * Start processing a video asynchronously.
     */
    @Async
    public void startProcessing(String jobId) {
        VideoProcessingJob job = processingJobRepository.findById(jobId)
                .orElseThrow(() -> new ResourceNotFoundException("Processing job not found: " + jobId));
        
        try {
            // Update status to PROCESSING
            job.setStatus("PROCESSING");
            job.setProgress(10);
            processingJobRepository.save(job);
            updateVideoStatus(job.getVideoId(), "PROCESSING");

            
            // Send to processing service
            File videoFile = new File(job.getSourceFilePath());
            if (!videoFile.exists()) {
                throw new RuntimeException("Source video file not found: " + job.getSourceFilePath());
            }
            
            VideoProcessingClient.ProcessingResponse response = processingClient.sendForProcessing(
                    job.getVideoId(), videoFile);
            
            if (response.isSuccess()) {
                job.setProcessingId(response.getProcessingId());
                job.setProgress(25);
                processingJobRepository.save(job);
                log.info("Video {} sent for processing, processingId: {}", job.getVideoId(), response.getProcessingId());
            } else {
                handleFailure(job, "Failed to send video for processing: " + response.getError());
            }
            
        } catch (Exception e) {
            log.error("Error starting processing for job {}: {}", jobId, e.getMessage());
            handleFailure(job, e.getMessage());
        }
    }

    /**
     * Get processing status for a video.
     */
    public VideoUploadDto.ProcessingStatus getStatus(String videoId) {
        Optional<VideoProcessingJob> jobOpt = processingJobRepository.findByVideoId(videoId);
        
        if (jobOpt.isEmpty()) {
            // Check video directly
            Video video = videoRepository.findById(videoId)
                    .orElseThrow(() -> new ResourceNotFoundException("Video not found: " + videoId));
            
            return VideoUploadDto.ProcessingStatus.builder()
                    .videoId(videoId)
                    .status(video.getProcessingStatus())
                    .progress(calculateProgress(video.getProcessingStatus()))
                    .hlsManifestUrl(video.getHlsUrl())
                    .build();
        }
        
        VideoProcessingJob job = jobOpt.get();
        return VideoUploadDto.ProcessingStatus.builder()
                .videoId(videoId)
                .status(job.getStatus())
                .progress(job.getProgress())
                .hlsManifestUrl(job.getHlsUrl())
                .error(job.getErrorMessage())
                .build();
    }

    /**
     * Poll processing service for status updates.
     */
    @Transactional
    public void pollProcessingStatus(String videoId) {
        VideoProcessingJob job = processingJobRepository.findByVideoId(videoId)
                .orElseThrow(() -> new ResourceNotFoundException("Processing job not found for video: " + videoId));
        
        if (job.getProcessingId() == null) {
            return;
        }
        
        VideoProcessingClient.ProcessingStatusResponse response = processingClient.getProcessingStatus(videoId);
        
        if (response.isSuccess()) {
            job.setStatus(response.getStatus());
            job.setProgress(response.getProgress() != null ? response.getProgress() : job.getProgress());
            
            if ("COMPLETED".equals(response.getStatus())) {
                handleCompletion(job, response.getHlsUrl());
            } else if ("FAILED".equals(response.getStatus())) {
                handleFailure(job, response.getErrorMessage());
            } else {
                processingJobRepository.save(job);
                updateVideoStatus(job.getVideoId(), response.getStatus());
            }
        }
    }


    /**
     * Handle processing completion.
     */
    @Transactional
    public void handleCompletion(String videoId, String hlsUrl) {
        VideoProcessingJob job = processingJobRepository.findByVideoId(videoId)
                .orElse(null);
        
        if (job != null) {
            handleCompletion(job, hlsUrl);
        } else {
            // Update video directly if no job exists
            Video video = videoRepository.findById(videoId)
                    .orElseThrow(() -> new ResourceNotFoundException("Video not found: " + videoId));
            video.setProcessingStatus("COMPLETED");
            video.setHlsUrl(hlsUrl);
            videoRepository.save(video);
            log.info("Video {} processing completed, hlsUrl: {}", videoId, hlsUrl);
        }
    }

    private void handleCompletion(VideoProcessingJob job, String hlsUrl) {
        job.setStatus("COMPLETED");
        job.setProgress(100);
        job.setHlsUrl(hlsUrl);
        job.setCompletedAt(LocalDateTime.now());
        processingJobRepository.save(job);
        
        // Update video entity
        Video video = videoRepository.findById(job.getVideoId())
                .orElseThrow(() -> new ResourceNotFoundException("Video not found: " + job.getVideoId()));
        video.setProcessingStatus("COMPLETED");
        video.setHlsUrl(hlsUrl);
        videoRepository.save(video);
        
        log.info("Video {} processing completed, hlsUrl: {}", job.getVideoId(), hlsUrl);
    }

    /**
     * Handle processing failure.
     */
    @Transactional
    public void handleFailure(String videoId, String errorMessage) {
        VideoProcessingJob job = processingJobRepository.findByVideoId(videoId)
                .orElse(null);
        
        if (job != null) {
            handleFailure(job, errorMessage);
        } else {
            // Update video directly if no job exists
            Video video = videoRepository.findById(videoId)
                    .orElseThrow(() -> new ResourceNotFoundException("Video not found: " + videoId));
            video.setProcessingStatus("FAILED");
            videoRepository.save(video);
            log.error("Video {} processing failed: {}", videoId, errorMessage);
        }
    }

    private void handleFailure(VideoProcessingJob job, String errorMessage) {
        job.setStatus("FAILED");
        job.setErrorMessage(errorMessage);
        job.setCompletedAt(LocalDateTime.now());
        processingJobRepository.save(job);
        
        // Update video entity
        updateVideoStatus(job.getVideoId(), "FAILED");
        
        log.error("Video {} processing failed: {}", job.getVideoId(), errorMessage);
    }

    private void updateVideoStatus(String videoId, String status) {
        videoRepository.findById(videoId).ifPresent(video -> {
            video.setProcessingStatus(status);
            videoRepository.save(video);
        });
    }

    private int calculateProgress(String status) {
        return switch (status) {
            case "PENDING" -> 0;
            case "UPLOADING" -> 25;
            case "PROCESSING" -> 50;
            case "COMPLETED" -> 100;
            case "FAILED" -> 0;
            default -> 0;
        };
    }

    /**
     * Get all jobs with given statuses (for polling).
     */
    public List<VideoProcessingJob> getJobsByStatuses(List<String> statuses) {
        return processingJobRepository.findByStatusIn(statuses);
    }
}
