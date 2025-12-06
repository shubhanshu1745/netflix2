package com.netflix.search.consumer;

import com.netflix.common.event.VideoMetadataEvent;
import com.netflix.search.document.VideoDocument;
import com.netflix.search.service.SearchService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
@Slf4j
public class VideoEventConsumer {

    private final SearchService searchService;

    @KafkaListener(topics = "video.metadata.events", groupId = "search-service-group")
    public void handleVideoEvent(VideoMetadataEvent event) {
        log.info("Received video event: {} for video: {}", event.getEventType(), event.getVideoId());

        switch (event.getEventType()) {
            case "CREATED", "UPDATED" -> indexVideo(event);
            case "DELETED" -> searchService.deleteVideo(event.getVideoId());
            default -> log.warn("Unknown event type: {}", event.getEventType());
        }
    }

    private void indexVideo(VideoMetadataEvent event) {
        VideoDocument document = VideoDocument.builder()
                .id(event.getVideoId())
                .title(event.getTitle())
                .description(event.getDescription())
                .genres(event.getGenres())
                .cast(event.getCast())
                .releaseYear(event.getReleaseYear())
                .rating(event.getRating())
                .thumbnailUrl(event.getThumbnailUrl())
                .build();
        searchService.indexVideo(document);
    }
}
