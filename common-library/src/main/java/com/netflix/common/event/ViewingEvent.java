package com.netflix.common.event;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;

/**
 * Event published when a user performs viewing actions.
 * Used for analytics and viewing history tracking.
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class ViewingEvent {
    
    private String userId;
    private String videoId;
    
    /**
     * Type of event: START, PAUSE, SEEK, HEARTBEAT, COMPLETE
     */
    private String eventType;
    
    private Long position;
    private Long duration;
    private Instant timestamp;
}
