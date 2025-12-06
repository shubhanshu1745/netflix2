package com.netflix.auth.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

public class AdminProducerDto {

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class ProducerResponse {
        private String id;
        private String email;
        private String name;
        private String companyName;
        private String status;
        private LocalDateTime verifiedAt;
        private LocalDateTime createdAt;
        private long contentCount;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class ProducerDetailResponse {
        private String id;
        private String email;
        private String name;
        private String companyName;
        private String website;
        private String description;
        private String status;
        private LocalDateTime verifiedAt;
        private String verifiedBy;
        private LocalDateTime createdAt;
        private LocalDateTime lastActive;
        private long contentCount;
        private long totalViews;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class CreateProducerRequest {
        @NotBlank @Email
        private String email;
        @NotBlank
        private String name;
        private String companyName;
        private String website;
        private String description;
    }

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class SuspendProducerRequest {
        private String reason;
    }
}
