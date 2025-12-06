package com.netflix.streaming.service;

import com.netflix.common.event.ViewingEvent;
import com.netflix.streaming.dto.StreamingDto;
import com.netflix.streaming.entity.StreamSession;
import com.netflix.streaming.repository.StreamSessionRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.Arrays;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
@Slf4j
public class StreamingService {

    private static final String VIEWING_EVENTS_TOPIC = "viewing.events";
    private static final String HLS_BASE_URL = "http://localhost:9000/hls-videos";
    
    // Quality tiers by subscription
    private static final Map<String, List<String>> QUALITY_TIERS = Map.of(
            "FREE", List.of("240p", "480p"),
            "BASIC", List.of("240p", "480p", "720p"),
            "PREMIUM", List.of("240p", "480p", "720p", "1080p")
    );

    private final StreamSessionRepository sessionRepository;
    private final KafkaTemplate<String, Object> kafkaTemplate;

    public StreamingDto.ManifestResponse getManifest(String videoId, String subscriptionTier) {
        List<String> allowedQualities = QUALITY_TIERS.getOrDefault(subscriptionTier, QUALITY_TIERS.get("FREE"));
        
        List<StreamingDto.QualityLevel> qualities = Arrays.asList(
                createQualityLevel("240p", 400000, "426x240", allowedQualities),
                createQualityLevel("480p", 800000, "854x480", allowedQualities),
                createQualityLevel("720p", 2000000, "1280x720", allowedQualities),
                createQualityLevel("1080p", 4000000, "1920x1080", allowedQualities)
        );

        return StreamingDto.ManifestResponse.builder()
                .videoId(videoId)
                .masterManifestUrl(HLS_BASE_URL + "/" + videoId + "/master.m3u8")
                .availableQualities(qualities)
                .build();
    }

    private StreamingDto.QualityLevel createQualityLevel(String quality, int bandwidth, String resolution, List<String> allowed) {
        return StreamingDto.QualityLevel.builder()
                .quality(quality)
                .bandwidth(bandwidth)
                .resolution(resolution)
                .available(allowed.contains(quality))
                .build();
    }

    public StreamSession createSession(String userId, StreamingDto.CreateSessionRequest request) {
        StreamSession session = StreamSession.builder()
                .userId(userId)
                .videoId(request.getVideoId())
                .quality(request.getQuality())
                .position(0L)
                .build();
        session = sessionRepository.save(session);
        publishViewingEvent(userId, request.getVideoId(), "START", 0L);
        return session;
    }

    public StreamSession updateSession(String sessionId, StreamingDto.UpdateSessionRequest request) {
        StreamSession session = sessionRepository.findById(sessionId)
                .orElseThrow(() -> new RuntimeException("Session not found"));
        
        if (request.getPosition() != null) session.setPosition(request.getPosition());
        if (request.getQuality() != null) session.setQuality(request.getQuality());
        
        session = sessionRepository.save(session);
        publishViewingEvent(session.getUserId(), session.getVideoId(), "HEARTBEAT", session.getPosition());
        return session;
    }

    public StreamSession getSession(String sessionId) {
        return sessionRepository.findById(sessionId)
                .orElseThrow(() -> new RuntimeException("Session not found"));
    }

    public StreamSession getOrCreateSession(String userId, String videoId) {
        return sessionRepository.findByUserIdAndVideoId(userId, videoId)
                .orElseGet(() -> createSession(userId, StreamingDto.CreateSessionRequest.builder()
                        .videoId(videoId).quality("480p").build()));
    }

    public void endSession(String sessionId) {
        StreamSession session = sessionRepository.findById(sessionId)
                .orElseThrow(() -> new RuntimeException("Session not found"));
        publishViewingEvent(session.getUserId(), session.getVideoId(), "END", session.getPosition());
        sessionRepository.delete(session);
        log.info("Ended session {} for user {}", sessionId, session.getUserId());
    }

    private void publishViewingEvent(String userId, String videoId, String eventType, Long position) {
        ViewingEvent event = ViewingEvent.builder()
                .userId(userId)
                .videoId(videoId)
                .eventType(eventType)
                .position(position)
                .timestamp(Instant.now())
                .build();
        kafkaTemplate.send(VIEWING_EVENTS_TOPIC, videoId, event);
        log.debug("Published {} event for user {} video {}", eventType, userId, videoId);
    }
}
