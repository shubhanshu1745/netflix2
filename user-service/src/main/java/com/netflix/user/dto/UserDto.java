package com.netflix.user.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Map;

public class UserDto {

    @Data
    @Builder
    @AllArgsConstructor
    @NoArgsConstructor
    public static class CreateProfileRequest {
        private String userId;
        private String name;
        private String avatarUrl;
        private Map<String, Object> preferences;
    }

    @Data
    @Builder
    @AllArgsConstructor
    @NoArgsConstructor
    public static class UpdateProfileRequest {
        private String name;
        private String avatarUrl;
        private Map<String, Object> preferences;
    }

    @Data
    @Builder
    @AllArgsConstructor
    @NoArgsConstructor
    public static class WatchlistRequest {
        private String videoId;
    }

    @Data
    @Builder
    @AllArgsConstructor
    @NoArgsConstructor
    public static class ViewingEventRequest {
        private String videoId;
        private Long duration;
        private Double completionPct;
    }

    @Data
    @Builder
    @AllArgsConstructor
    @NoArgsConstructor
    public static class DeviceRequest {
        private String deviceType;
        private String deviceName;
    }
}
