package com.netflix.auth.dto;

import com.netflix.auth.entity.AdminRole;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * DTOs for admin authentication operations.
 */
public class AdminAuthDto {

    /**
     * Request for admin login.
     */
    @Data
    @AllArgsConstructor
    @NoArgsConstructor
    public static class LoginRequest {
        private String email;
        private String password;
    }

    /**
     * Response for successful admin authentication.
     */
    @Data
    @Builder
    @AllArgsConstructor
    @NoArgsConstructor
    public static class AuthResponse {
        private String token;
        private String refreshToken;
        private AdminUserDto user;
        private Long expiresIn;
    }

    /**
     * Admin user information returned in auth responses.
     */
    @Data
    @Builder
    @AllArgsConstructor
    @NoArgsConstructor
    public static class AdminUserDto {
        private String id;
        private String email;
        private String name;
        private AdminRole role;
        private List<String> permissions;
        private String lastLogin;
        private String createdAt;
    }

    /**
     * Request for refreshing admin token.
     */
    @Data
    @AllArgsConstructor
    @NoArgsConstructor
    public static class RefreshRequest {
        private String refreshToken;
    }

    /**
     * Request for admin logout.
     */
    @Data
    @AllArgsConstructor
    @NoArgsConstructor
    public static class LogoutRequest {
        private String refreshToken;
    }
}
