package com.netflix.recommendation.service;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.netflix.recommendation.client.VideoCatalogClient;
import com.netflix.recommendation.dto.RecommendationDto;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class RecommendationService {

    private static final Duration PERSONALIZED_TTL = Duration.ofHours(1);
    private static final Duration TRENDING_TTL = Duration.ofMinutes(15);
    private static final Duration SIMILAR_TTL = Duration.ofHours(24);

    private final StringRedisTemplate redisTemplate;
    private final ObjectMapper objectMapper;
    private final VideoCatalogClient videoCatalogClient;

    public RecommendationDto.RecommendationResponse getPersonalized(String userId) {
        log.info("Fetching personalized recommendations for userId: {}", userId);
        String cacheKey = "rec:personal:" + userId;
        
        List<RecommendationDto.VideoRecommendation> cached = getFromCache(cacheKey);
        if (cached != null) {
            log.debug("Cache hit for personalized recommendations, userId: {}, count: {}", userId, cached.size());
            return RecommendationDto.RecommendationResponse.builder()
                    .type("personalized")
                    .videos(cached)
                    .fromCache(true)
                    .build();
        }

        log.debug("Cache miss for personalized recommendations, generating new, userId: {}", userId);
        List<RecommendationDto.VideoRecommendation> recommendations = generatePersonalizedRecommendations(userId);
        saveToCache(cacheKey, recommendations, PERSONALIZED_TTL);

        log.info("Generated {} personalized recommendations for userId: {}", recommendations.size(), userId);
        return RecommendationDto.RecommendationResponse.builder()
                .type("personalized")
                .videos(recommendations)
                .fromCache(false)
                .build();
    }

    public RecommendationDto.RecommendationResponse getTrending() {
        log.info("Fetching trending recommendations");
        String cacheKey = "rec:trending";
        
        List<RecommendationDto.VideoRecommendation> cached = getFromCache(cacheKey);
        if (cached != null) {
            log.debug("Cache hit for trending recommendations, count: {}", cached.size());
            return RecommendationDto.RecommendationResponse.builder()
                    .type("trending")
                    .videos(cached)
                    .fromCache(true)
                    .build();
        }

        log.debug("Cache miss for trending recommendations, generating new");
        List<RecommendationDto.VideoRecommendation> trending = generateTrendingRecommendations();
        saveToCache(cacheKey, trending, TRENDING_TTL);

        log.info("Generated {} trending recommendations", trending.size());
        return RecommendationDto.RecommendationResponse.builder()
                .type("trending")
                .videos(trending)
                .fromCache(false)
                .build();
    }

    public RecommendationDto.RecommendationResponse getSimilar(String videoId) {
        log.info("Fetching similar recommendations for videoId: {}", videoId);
        String cacheKey = "rec:similar:" + videoId;
        
        List<RecommendationDto.VideoRecommendation> cached = getFromCache(cacheKey);
        if (cached != null) {
            log.debug("Cache hit for similar recommendations, videoId: {}, count: {}", videoId, cached.size());
            return RecommendationDto.RecommendationResponse.builder()
                    .type("similar")
                    .videos(cached)
                    .fromCache(true)
                    .build();
        }

        log.debug("Cache miss for similar recommendations, generating new, videoId: {}", videoId);
        List<RecommendationDto.VideoRecommendation> similar = generateSimilarRecommendations(videoId);
        saveToCache(cacheKey, similar, SIMILAR_TTL);

        log.info("Generated {} similar recommendations for videoId: {}", similar.size(), videoId);
        return RecommendationDto.RecommendationResponse.builder()
                .type("similar")
                .videos(similar)
                .fromCache(false)
                .build();
    }

    private List<RecommendationDto.VideoRecommendation> generatePersonalizedRecommendations(String userId) {
        log.debug("Generating personalized recommendations for userId: {}", userId);
        
        try {
            List<Map<String, Object>> videos = videoCatalogClient.getTrendingVideos(10);
            if (videos.isEmpty()) {
                log.warn("No videos from catalog, returning mock recommendations for userId: {}", userId);
                return getMockRecommendations();
            }
            
            List<RecommendationDto.VideoRecommendation> recommendations = videos.stream()
                    .map(v -> mapToRecommendation(v, 0.9 + Math.random() * 0.1))
                    .collect(Collectors.toList());
            
            log.debug("Generated {} personalized recommendations from catalog for userId: {}", 
                    recommendations.size(), userId);
            return recommendations;
        } catch (Exception e) {
            log.error("Error generating personalized recommendations for userId: {}, error: {}", 
                    userId, e.getMessage());
            return getMockRecommendations();
        }
    }

    private List<RecommendationDto.VideoRecommendation> generateTrendingRecommendations() {
        log.debug("Generating trending recommendations");
        
        try {
            List<Map<String, Object>> videos = videoCatalogClient.getTrendingVideos(10);
            if (videos.isEmpty()) {
                log.warn("No videos from catalog, returning mock trending recommendations");
                return getMockRecommendations();
            }
            
            double baseScore = 1.0;
            List<RecommendationDto.VideoRecommendation> result = new ArrayList<>();
            for (Map<String, Object> video : videos) {
                result.add(mapToRecommendation(video, baseScore));
                baseScore -= 0.02;
            }
            
            log.debug("Generated {} trending recommendations from catalog", result.size());
            return result;
        } catch (Exception e) {
            log.error("Error generating trending recommendations, error: {}", e.getMessage());
            return getMockRecommendations();
        }
    }

    private List<RecommendationDto.VideoRecommendation> generateSimilarRecommendations(String videoId) {
        log.debug("Generating similar recommendations for videoId: {}", videoId);
        
        try {
            Map<String, Object> video = videoCatalogClient.getVideoById(videoId);
            if (video == null) {
                log.warn("Video not found for similar recommendations, videoId: {}", videoId);
                return getMockRecommendations();
            }
            
            Object genresObj = video.get("genres");
            if (genresObj == null) {
                log.warn("Video has no genres for similar recommendations, videoId: {}", videoId);
                return getMockRecommendations();
            }
            
            @SuppressWarnings("unchecked")
            List<String> genres = (List<String>) genresObj;
            if (genres.isEmpty()) {
                log.warn("Video genres list is empty, videoId: {}", videoId);
                return getMockRecommendations();
            }
            
            String primaryGenre = genres.get(0);
            log.debug("Finding similar videos by genre: {} for videoId: {}", primaryGenre, videoId);
            
            List<Map<String, Object>> similarVideos = videoCatalogClient.getVideosByGenre(primaryGenre, 10);
            List<RecommendationDto.VideoRecommendation> result = similarVideos.stream()
                    .filter(v -> !videoId.equals(v.get("id")))
                    .map(v -> mapToRecommendation(v, 0.7 + Math.random() * 0.2))
                    .limit(8)
                    .collect(Collectors.toList());
            
            log.debug("Generated {} similar recommendations for videoId: {}", result.size(), videoId);
            return result;
        } catch (Exception e) {
            log.error("Error generating similar recommendations for videoId: {}, error: {}", 
                    videoId, e.getMessage());
            return getMockRecommendations();
        }
    }

    @SuppressWarnings("unchecked")
    private RecommendationDto.VideoRecommendation mapToRecommendation(Map<String, Object> video, double relevance) {
        String videoId = (String) video.get("id");
        log.trace("Mapping video to recommendation, videoId: {}, relevance: {}", videoId, relevance);
        
        return RecommendationDto.VideoRecommendation.builder()
                .videoId(videoId)
                .title((String) video.get("title"))
                .genres((List<String>) video.get("genres"))
                .rating(video.get("rating") != null ? ((Number) video.get("rating")).doubleValue() : 0.0)
                .relevanceScore(relevance)
                .thumbnailUrl((String) video.get("thumbnailUrl"))
                .build();
    }

    private List<RecommendationDto.VideoRecommendation> getMockRecommendations() {
        log.debug("Returning mock recommendations as fallback");
        return List.of(
                createMockVideo("v1", "Action Movie 1", List.of("Action", "Thriller"), 8.5, 0.95),
                createMockVideo("v2", "Drama Series", List.of("Drama"), 9.0, 0.90),
                createMockVideo("v3", "Comedy Special", List.of("Comedy"), 7.8, 0.85));
    }

    private RecommendationDto.VideoRecommendation createMockVideo(String id, String title, List<String> genres,
            double rating, double relevance) {
        return RecommendationDto.VideoRecommendation.builder()
                .videoId(id).title(title).genres(genres).rating(rating).relevanceScore(relevance)
                .thumbnailUrl("https://picsum.photos/seed/" + id + "/400/600")
                .build();
    }

    public void updateRecommendationsForNewVideo(String message) {
        log.info("Processing new video event for recommendation update");
        try {
            com.netflix.common.event.VideoMetadataEvent event = objectMapper.readValue(message,
                    com.netflix.common.event.VideoMetadataEvent.class);
            log.info("Updating recommendations for new video, videoId: {}, title: {}", 
                    event.getVideoId(), event.getTitle());
            
            redisTemplate.delete("rec:trending");
            log.debug("Invalidated trending cache due to new video: {}", event.getVideoId());
        } catch (Exception e) {
            log.error("Error processing new video event for recommendations, error: {}", e.getMessage(), e);
        }
    }

    public void updateUserRecommendations(String message) {
        log.info("Processing viewing event for user recommendation update");
        try {
            com.netflix.common.event.ViewingEvent event = objectMapper.readValue(message,
                    com.netflix.common.event.ViewingEvent.class);
            
            String userId = event.getUserId();
            log.info("Updating recommendations for user viewing event, userId: {}, videoId: {}", 
                    userId, event.getVideoId());
            
            String cacheKey = "rec:personal:" + userId;
            redisTemplate.delete(cacheKey);
            log.debug("Invalidated personalized cache for userId: {}", userId);
        } catch (Exception e) {
            log.error("Error processing viewing event for user recommendations, error: {}", e.getMessage(), e);
        }
    }

    public void updateTrendingVideos(String message) {
        log.info("Processing video rating event for trending update");
        try {
            com.netflix.common.event.VideoMetadataEvent event = objectMapper.readValue(message,
                    com.netflix.common.event.VideoMetadataEvent.class);
            log.info("Updating trending videos due to rating change, videoId: {}", event.getVideoId());
            
            redisTemplate.delete("rec:trending");
            log.debug("Invalidated trending cache due to rating change");
        } catch (Exception e) {
            log.error("Error processing rating event for trending update, error: {}", e.getMessage(), e);
        }
    }

    public void invalidateUserCache(String userId) {
        log.info("Manually invalidating recommendation cache for userId: {}", userId);
        String cacheKey = "rec:personal:" + userId;
        Boolean deleted = redisTemplate.delete(cacheKey);
        log.debug("Cache invalidation result for userId {}: {}", userId, deleted);
    }

    public void invalidateTrendingCache() {
        log.info("Manually invalidating trending recommendations cache");
        Boolean deleted = redisTemplate.delete("rec:trending");
        log.debug("Trending cache invalidation result: {}", deleted);
    }

    public void invalidateSimilarCache(String videoId) {
        log.info("Manually invalidating similar recommendations cache for videoId: {}", videoId);
        String cacheKey = "rec:similar:" + videoId;
        Boolean deleted = redisTemplate.delete(cacheKey);
        log.debug("Similar cache invalidation result for videoId {}: {}", videoId, deleted);
    }

    private List<RecommendationDto.VideoRecommendation> getFromCache(String key) {
        try {
            String json = redisTemplate.opsForValue().get(key);
            if (json != null) {
                List<RecommendationDto.VideoRecommendation> result = objectMapper.readValue(json, new TypeReference<>() {});
                log.trace("Cache hit for key: {}, entries: {}", key, result.size());
                return result;
            }
            log.trace("Cache miss for key: {}", key);
        } catch (Exception e) {
            log.warn("Cache read failed for key: {}, error: {}", key, e.getMessage());
        }
        return null;
    }

    private void saveToCache(String key, List<RecommendationDto.VideoRecommendation> data, Duration ttl) {
        try {
            String json = objectMapper.writeValueAsString(data);
            redisTemplate.opsForValue().set(key, json, ttl);
            log.trace("Cached {} entries to key: {} with TTL: {}", data.size(), key, ttl);
        } catch (Exception e) {
            log.warn("Cache write failed for key: {}, error: {}", key, e.getMessage());
        }
    }
}
