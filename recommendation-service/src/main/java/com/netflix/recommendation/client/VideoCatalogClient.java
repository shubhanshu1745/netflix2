package com.netflix.recommendation.client;

import com.netflix.common.dto.ApiResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;

import java.util.Collections;
import java.util.List;
import java.util.Map;

@Component
@RequiredArgsConstructor
@Slf4j
public class VideoCatalogClient {

    private final RestTemplate restTemplate;

    @Value("${video-catalog.url:http://video-catalog-service}")
    private String videoCatalogUrl;

    @SuppressWarnings("unchecked")
    public List<Map<String, Object>> getTrendingVideos(int limit) {
        try {
            String url = videoCatalogUrl + "/api/v1/videos/trending?limit=" + limit;
            ResponseEntity<Map<String, Object>> response = restTemplate.exchange(
                    url, HttpMethod.GET, null,
                    new ParameterizedTypeReference<>() {});
            
            if (response.getBody() != null && response.getBody().get("data") != null) {
                return (List<Map<String, Object>>) response.getBody().get("data");
            }
        } catch (Exception e) {
            log.error("Error fetching trending videos", e);
        }
        return Collections.emptyList();
    }

    @SuppressWarnings("unchecked")
    public List<Map<String, Object>> getTop10Videos() {
        try {
            String url = videoCatalogUrl + "/api/v1/videos/top-10";
            ResponseEntity<Map<String, Object>> response = restTemplate.exchange(
                    url, HttpMethod.GET, null,
                    new ParameterizedTypeReference<>() {});
            
            if (response.getBody() != null && response.getBody().get("data") != null) {
                return (List<Map<String, Object>>) response.getBody().get("data");
            }
        } catch (Exception e) {
            log.error("Error fetching top 10 videos", e);
        }
        return Collections.emptyList();
    }

    @SuppressWarnings("unchecked")
    public Map<String, Object> getVideoById(String videoId) {
        try {
            String url = videoCatalogUrl + "/api/v1/videos/" + videoId;
            ResponseEntity<Map<String, Object>> response = restTemplate.exchange(
                    url, HttpMethod.GET, null,
                    new ParameterizedTypeReference<>() {});
            
            if (response.getBody() != null && response.getBody().get("data") != null) {
                return (Map<String, Object>) response.getBody().get("data");
            }
        } catch (Exception e) {
            log.error("Error fetching video by id: {}", videoId, e);
        }
        return null;
    }

    @SuppressWarnings("unchecked")
    public List<Map<String, Object>> getVideosByGenre(String genre, int limit) {
        try {
            String url = videoCatalogUrl + "/api/v1/videos/genre/" + genre + "?size=" + limit;
            ResponseEntity<Map<String, Object>> response = restTemplate.exchange(
                    url, HttpMethod.GET, null,
                    new ParameterizedTypeReference<>() {});
            
            if (response.getBody() != null && response.getBody().get("data") != null) {
                Map<String, Object> pageData = (Map<String, Object>) response.getBody().get("data");
                return (List<Map<String, Object>>) pageData.get("content");
            }
        } catch (Exception e) {
            log.error("Error fetching videos by genre: {}", genre, e);
        }
        return Collections.emptyList();
    }
}
