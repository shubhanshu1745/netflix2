package com.netflix.common.event;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;
import java.util.List;

/**
 * Event published when video metadata is created, updated, or deleted.
 * Used for search indexing and notifications.
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class VideoMetadataEvent {
    
    /**
     * Type of event: CREATED, UPDATED, DELETED
     */
    private String eventType;
    
    private String videoId;
    private String title;
    private String description;
    private List<String> genres;
    private List<String> cast;
    private Integer releaseYear;
    private Integer duration;
    private String thumbnailUrl;
    private String hlsUrl;
    private Double rating;
    private Instant timestamp;
}