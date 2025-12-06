package com.netflix.catalog.service;

import com.netflix.catalog.dto.VideoDto;
import com.netflix.catalog.entity.Video;
import com.netflix.catalog.repository.VideoRepository;
import com.netflix.common.event.VideoMetadataEvent;
import com.netflix.common.exception.ResourceNotFoundException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class VideoService {

    private static final String VIDEO_EVENTS_TOPIC = "video.metadata.events";
    
    private final VideoRepository videoRepository;
    private final KafkaTemplate<String, Object> kafkaTemplate;

    public Video createVideo(VideoDto.CreateRequest request) {
        Video video = Video.builder()
                .title(request.getTitle())
                .description(request.getDescription())
                .releaseYear(request.getReleaseYear())
                .duration(request.getDuration())
                .thumbnailUrl(request.getThumbnailUrl())
                .hlsUrl(request.getHlsUrl())
                .genres(request.getGenres())
                .cast(request.getCast())
                .rating(request.getRating())
                .active(true)
                .build();
        Video saved = videoRepository.save(video);
        publishEvent(saved, "CREATED");
        return saved;
    }

    public Video getVideo(String id) {
        return videoRepository.findByIdAndActiveTrue(id)
                .orElseThrow(() -> new ResourceNotFoundException("Video not found: " + id));
    }

    public Page<Video> listVideos(Pageable pageable) {
        return videoRepository.findByActiveTrue(pageable);
    }

    public Page<Video> getVideosByGenre(String genre, Pageable pageable) {
        // Pass genre as JSON array string for PostgreSQL jsonb @> operator
        String genreJson = "[\"" + genre + "\"]";
        return videoRepository.findByGenreOrderByReleaseYearDesc(genreJson, pageable);
    }

    @Transactional
    public Video updateVideo(String id, VideoDto.UpdateRequest request) {
        Video video = getVideo(id);
        if (request.getTitle() != null) video.setTitle(request.getTitle());
        if (request.getDescription() != null) video.setDescription(request.getDescription());
        if (request.getReleaseYear() != null) video.setReleaseYear(request.getReleaseYear());
        if (request.getDuration() != null) video.setDuration(request.getDuration());
        if (request.getThumbnailUrl() != null) video.setThumbnailUrl(request.getThumbnailUrl());
        if (request.getHlsUrl() != null) video.setHlsUrl(request.getHlsUrl());
        if (request.getGenres() != null) video.setGenres(request.getGenres());
        if (request.getCast() != null) video.setCast(request.getCast());
        if (request.getRating() != null) video.setRating(request.getRating());
        Video saved = videoRepository.save(video);
        publishEvent(saved, "UPDATED");
        return saved;
    }

    @Transactional
    public void deleteVideo(String id) {
        Video video = getVideo(id);
        video.setActive(false);
        videoRepository.save(video);
        publishEvent(video, "DELETED");
    }

    private void publishEvent(Video video, String eventType) {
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
    }
    
    public List<VideoDto.VideoRow> getBrowseRows() {
        List<VideoDto.VideoRow> rows = new ArrayList<>();
        
        // Trending Now
        rows.add(VideoDto.VideoRow.builder()
                .id("trending")
                .title("Trending Now")
                .type("TRENDING")
                .videos(getTrending(10))
                .build());
        
        // Top 10
        rows.add(VideoDto.VideoRow.builder()
                .id("top-10")
                .title("Top 10 in Your Country Today")
                .type("TOP_10")
                .videos(getTop10())
                .build());
        
        // New Releases
        rows.add(VideoDto.VideoRow.builder()
                .id("new-releases")
                .title("New Releases")
                .type("NEW_RELEASES")
                .videos(getNewReleases(10))
                .build());
        
        // Genre-based rows
        addGenreRow(rows, "Action", "action");
        addGenreRow(rows, "Drama", "drama");
        addGenreRow(rows, "Sci-Fi", "sci-fi");
        addGenreRow(rows, "Comedy", "comedy");
        addGenreRow(rows, "Thriller", "thriller");
        addGenreRow(rows, "Horror", "horror");
        
        return rows;
    }
    
    private void addGenreRow(List<VideoDto.VideoRow> rows, String genre, String genreId) {
        // Pass genre as JSON array string for PostgreSQL jsonb @> operator
        String genreJson = "[\"" + genre + "\"]";
        List<Video> genreVideos = videoRepository.findByGenreOrderByReleaseYearDesc(
                genreJson, org.springframework.data.domain.PageRequest.of(0, 10)).getContent();
        if (!genreVideos.isEmpty()) {
            rows.add(VideoDto.VideoRow.builder()
                    .id("genre-" + genreId)
                    .title(genre + " Movies")
                    .type("GENRE")
                    .genreId(genreId)
                    .videos(genreVideos)
                    .build());
        }
    }
    
    public List<Video> getTrending(int limit) {
        return videoRepository.findByActiveTrueOrderByViewCountDesc(
                org.springframework.data.domain.PageRequest.of(0, limit)).getContent();
    }
    
    public List<Video> getNewReleases(int limit) {
        return videoRepository.findByActiveTrueOrderByCreatedAtDesc(
                org.springframework.data.domain.PageRequest.of(0, limit)).getContent();
    }
    
    public List<Video> getTop10() {
        return videoRepository.findByActiveTrueOrderByRatingDesc(
                org.springframework.data.domain.PageRequest.of(0, 10)).getContent();
    }
    
    public void updateProgress(String videoId, VideoDto.ProgressRequest request) {
        // For now, just log the progress update
        // In a full implementation, this would save to a user_progress table
        log.info("Progress update for video {}: {} seconds", videoId, request.getProgressSeconds());
    }
    
    public VideoDto.ProgressResponse getProgress(String videoId) {
        // Return empty progress for now
        return VideoDto.ProgressResponse.builder()
                .videoId(videoId)
                .progressSeconds(0)
                .completed(false)
                .build();
    }
}
