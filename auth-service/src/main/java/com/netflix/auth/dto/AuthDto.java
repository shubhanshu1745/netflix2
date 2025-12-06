package com.netflix.auth.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

public class AuthDto {

    @Data
    @AllArgsConstructor
    @NoArgsConstructor
    public static class AuthRequest {
        private String email;
        private String password;
    }
    
    @Data
    @AllArgsConstructor
    @NoArgsConstructor
    public static class RegisterRequest {
        private String email;
        private String password;
        private String confirmPassword;
        private String firstName;
        private String lastName;
        private Boolean acceptTerms;
    }

    @Data
    @Builder
    @AllArgsConstructor
    @NoArgsConstructor
    public static class AuthResponse {
        private String accessToken;
        private String refreshToken;
        private String tokenType;
        private Long expiresIn;
        private AuthUser user;
    }
    
    @Data
    @Builder
    @AllArgsConstructor
    @NoArgsConstructor
    public static class AuthUser {
        private String id;
        private String email;
        private String username;
        private List<String> roles;
        private String subscriptionTier;
    }
    
    @Data
    @AllArgsConstructor
    @NoArgsConstructor
    public static class LogoutRequest {
        private String refreshToken;
    }
}
