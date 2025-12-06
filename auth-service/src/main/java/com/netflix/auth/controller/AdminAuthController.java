package com.netflix.auth.controller;

import com.netflix.auth.dto.AdminAuthDto;
import com.netflix.auth.service.AdminAuthService;
import com.netflix.common.dto.ApiResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

/**
 * Controller for admin authentication endpoints.
 * Handles admin login, logout, and token refresh operations.
 */
@RestController
@RequestMapping("/api/v1/admin/auth")
@RequiredArgsConstructor
public class AdminAuthController {

    private final AdminAuthService adminAuthService;

    /**
     * Admin login endpoint.
     * POST /api/v1/admin/auth/login
     * 
     * @param request Login credentials (email and password)
     * @return Auth response with tokens and user info on success
     */
    @PostMapping("/login")
    public ResponseEntity<ApiResponse<AdminAuthDto.AuthResponse>> login(
            @RequestBody AdminAuthDto.LoginRequest request) {
        AdminAuthDto.AuthResponse response = adminAuthService.login(request);
        return ResponseEntity.ok(ApiResponse.success(response, "Login successful"));
    }

    /**
     * Admin logout endpoint.
     * POST /api/v1/admin/auth/logout
     * 
     * @param authHeader Authorization header containing the access token
     * @param logoutRequest Optional request body containing refresh token
     * @return Success message
     */
    @PostMapping("/logout")
    public ResponseEntity<ApiResponse<String>> logout(
            @RequestHeader(value = "Authorization", required = false) String authHeader,
            @RequestBody(required = false) AdminAuthDto.LogoutRequest logoutRequest) {
        
        String accessToken = null;
        if (authHeader != null && authHeader.startsWith("Bearer ")) {
            accessToken = authHeader.substring(7);
        }
        
        String refreshToken = logoutRequest != null ? logoutRequest.getRefreshToken() : null;
        adminAuthService.logout(accessToken, refreshToken);
        
        return ResponseEntity.ok(ApiResponse.success("Logged out successfully", "Success"));
    }

    /**
     * Refresh admin access token.
     * POST /api/v1/admin/auth/refresh
     * 
     * @param request Request containing the refresh token
     * @return New auth response with fresh access token
     */
    @PostMapping("/refresh")
    public ResponseEntity<ApiResponse<AdminAuthDto.AuthResponse>> refreshToken(
            @RequestBody AdminAuthDto.RefreshRequest request) {
        AdminAuthDto.AuthResponse response = adminAuthService.refreshToken(request.getRefreshToken());
        return ResponseEntity.ok(ApiResponse.success(response, "Token refreshed successfully"));
    }

    /**
     * Handle invalid credentials exception.
     * Returns 401 Unauthorized without revealing which field was wrong.
     */
    @ExceptionHandler(AdminAuthService.InvalidCredentialsException.class)
    public ResponseEntity<ApiResponse<String>> handleInvalidCredentials(
            AdminAuthService.InvalidCredentialsException ex) {
        return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                .body(ApiResponse.error(ex.getMessage(), "UNAUTHORIZED"));
    }

    /**
     * Handle invalid token exception.
     * Returns 401 Unauthorized for expired or revoked tokens.
     */
    @ExceptionHandler(AdminAuthService.InvalidTokenException.class)
    public ResponseEntity<ApiResponse<String>> handleInvalidToken(
            AdminAuthService.InvalidTokenException ex) {
        return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                .body(ApiResponse.error(ex.getMessage(), "INVALID_TOKEN"));
    }
}
