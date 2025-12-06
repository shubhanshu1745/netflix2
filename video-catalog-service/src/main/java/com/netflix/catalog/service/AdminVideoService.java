package com.netflix.catalog.service;

import com.netflix.catalog.dto.AdminVideoDto;
import com.netflix.catalog.entity.Video;
import com.netflix.catalog.repository.VideoRepository;
import com.netflix.catalog.repository.VideoSpecifications;
import com.netflix.common.event.VideoMetadataEvent;
import com.netflix.common.exception.ResourceNotFoundException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
@Slf4j
public class AdminVideoService {

    private static final String VIDEO_EVENTS_TOPIC = "video.metadata.events";
    
    private final VideoRepository videoRepository;
    private final KafkaTemplate<String, Object> kafkaTemplate;

    /**
     * List all videos with pagination and optional filters (for admin)
     * Supports filtering by status, type, date range, and full-text search
     */
    public AdminVideoDto.VideoListResponse listVideos(int page, int size, String sortBy, 
                                                       String sortDir, AdminVideoDto.VideoFilter filter) {
        Sort sort = Sort.by(sortDir.equalsIgnoreCase("asc") ? Sort.Direction.ASC : Sort.Direction.DESC, 
                           sortBy != null ? sortBy : "createdAt");
        Pageable pageable = PageRequest.of(page, size, sort);
        
        // Build specification from filter
        Specification<Video> spec = Specification.where(null);
        
        if (filter != null) {
            if (filter.getSearchQuery() != null && !filter.getSearchQuery().isEmpty()) {
                spec = spec.and(VideoSpecifications.searchByTitleOrDescription(filter.getSearchQuery()));
            }
            if (filter.getStatus() != null && !filter.getStatus().isEmpty()) {
                spec = spec.and(VideoSpecifications.hasStatus(filter.getStatus()));
            }
            if (filter.getType() != null && !filter.getType().isEmpty()) {
                spec = spec.and(VideoSpecifications.hasType(filter.getType()));
            }
            if (filter.getStartDate() != null || filter.getEndDate() != null) {
                spec = spec.and(VideoSpecifications.createdBetween(filter.getStartDate(), filter.getEndDate()));
            }
        }
        
        Page<Video> videoPage = videoRepository.findAll(spec, pageable);

        
        return AdminVideoDto.VideoListResponse.builder()
                .videos(videoPage.getContent().stream().map(this::toVideoResponse).toList())
                .totalCount(videoPage.getTotalElements())
                .page(page)
                .pageSize(size)
                .totalPages(videoPage.getTotalPages())
                .build();
    }

    /**
     * Create a new video (admin)
     */
    @Transactional
    public AdminVideoDto.VideoResponse createVideo(AdminVideoDto.CreateRequest request) {
        Video video = Video.builder()
                .title(request.getTitle())
                .description(request.getDescription())
                .type(request.getType() != null ? request.getType() : "MOVIE")
                .releaseYear(request.getReleaseYear())
                .duration(request.getDuration())
                .maturityRating(request.getMaturityRating())
                .genres(request.getGenres())
                .cast(request.getCast())
                .director(request.getDirector())
                .thumbnailUrl(request.getThumbnailUrl())
                .hlsUrl(request.getHlsUrl())
                .rating(request.getRating())
                .processingStatus("PENDING")
                .active(true)
                .viewCount(0L)
                .build();
        
        Video saved = videoRepository.save(video);
        publishEvent(saved, "CREATED");
        log.info("Admin created video: {}", saved.getId());
        
        return toVideoResponse(saved);
    }

    /**
     * Get video by ID (admin - includes inactive videos)
     */
    public AdminVideoDto.VideoResponse getVideo(String id) {
        Video video = videoRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Video not found: " + id));
        return toVideoResponse(video);
    }

    /**
     * Update video metadata (admin)
     */
    @Transactional
    public AdminVideoDto.VideoResponse updateVideo(String id, AdminVideoDto.UpdateRequest request) {
        Video video = videoRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Video not found: " + id));
        
        if (request.getTitle() != null) video.setTitle(request.getTitle());
        if (request.getDescription() != null) video.setDescription(request.getDescription());
        if (request.getType() != null) video.setType(request.getType());
        if (request.getReleaseYear() != null) video.setReleaseYear(request.getReleaseYear());
        if (request.getDuration() != null) video.setDuration(request.getDuration());
        if (request.getMaturityRating() != null) video.setMaturityRating(request.getMaturityRating());
        if (request.getGenres() != null) video.setGenres(request.getGenres());
        if (request.getCast() != null) video.setCast(request.getCast());
        if (request.getDirector() != null) video.setDirector(request.getDirector());
        if (request.getThumbnailUrl() != null) video.setThumbnailUrl(request.getThumbnailUrl());
        if (request.getHlsUrl() != null) video.setHlsUrl(request.getHlsUrl());
        if (request.getRating() != null) video.setRating(request.getRating());
        if (request.getActive() != null) video.setActive(request.getActive());
        
        Video saved = videoRepository.save(video);
        publishEvent(saved, "UPDATED");
        log.info("Admin updated video: {}", saved.getId());
        
        return toVideoResponse(saved);
    }


    /**
     * Delete video (soft delete - sets active to false)
     */
    @Transactional
    public void deleteVideo(String id) {
        Video video = videoRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Video not found: " + id));
        
        video.setActive(false);
        videoRepository.save(video);
        publishEvent(video, "DELETED");
        log.info("Admin deleted video: {}", id);
    }

    /**
     * Hard delete video (permanently removes from database)
     */
    @Transactional
    public void hardDeleteVideo(String id) {
        Video video = videoRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Video not found: " + id));
        
        videoRepository.delete(video);
        publishEvent(video, "HARD_DELETED");
        log.info("Admin hard deleted video: {}", id);
    }

    /**
     * Update video processing status
     */
    @Transactional
    public AdminVideoDto.VideoResponse updateProcessingStatus(String id, String status) {
        Video video = videoRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Video not found: " + id));
        
        video.setProcessingStatus(status);
        Video saved = videoRepository.save(video);
        log.info("Updated processing status for video {}: {}", id, status);
        
        return toVideoResponse(saved);
    }

    private AdminVideoDto.VideoResponse toVideoResponse(Video video) {
        return AdminVideoDto.VideoResponse.builder()
                .id(video.getId())
                .title(video.getTitle())
                .description(video.getDescription())
                .type(video.getType())
                .releaseYear(video.getReleaseYear())
                .duration(video.getDuration())
                .maturityRating(video.getMaturityRating())
                .genres(video.getGenres())
                .cast(video.getCast())
                .director(video.getDirector())
                .thumbnailUrl(video.getThumbnailUrl())
                .hlsUrl(video.getHlsUrl())
                .rating(video.getRating())
                .viewCount(video.getViewCount())
                .active(video.getActive())
                .processingStatus(video.getProcessingStatus())
                .createdAt(video.getCreatedAt())
                .modifiedAt(video.getModifiedAt())
                .build();
    }

    private void publishEvent(Video video, String eventType) {
        try {
            VideoMetadataEvent event = VideoMetadataEvent.builder()
                    .eventType(eventType)
                    .videoId(video.getId())
                    .title(video.getTitle())
                    .description(video.getDescription())
                    .genres(video.getGenres())
                    .cast(video.getCast())
                    .releaseYear(video.getReleaseYear())
                    .duration(video.getDuration())
                    .thumbnailUrl(video.getThumbnailUrl())
                    .hlsUrl(video.getHlsUrl())
                    .rating(video.getRating())
                    .timestamp(Instant.now())
                    .build();
            kafkaTemplate.send(VIDEO_EVENTS_TOPIC, video.getId(), event);
            log.info("Published {} event for video: {}", eventType, video.getId());
        } catch (Exception e) {
            log.warn("Failed to publish event for video {}: {}", video.getId(), e.getMessage());
        }
    }
}
