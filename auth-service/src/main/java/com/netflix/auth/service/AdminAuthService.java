package com.netflix.auth.service;

import com.netflix.auth.dto.AdminAuthDto;
import com.netflix.auth.entity.AdminRole;
import com.netflix.auth.entity.AdminUser;
import com.netflix.auth.entity.RefreshToken;
import com.netflix.auth.repository.AdminUserRepository;
import com.netflix.auth.repository.RefreshTokenRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.time.Instant;
import java.util.HashMap;
import java.util.Map;

/**
 * Service for admin authentication operations.
 */
@Service
@RequiredArgsConstructor
public class AdminAuthService {

    private static final String TOKEN_BLACKLIST_PREFIX = "admin:token:blacklist:";
    private static final long ADMIN_ACCESS_TOKEN_EXPIRY_SECONDS = 3600; // 1 hour (shorter than user tokens)
    private static final long ADMIN_REFRESH_TOKEN_EXPIRY_MS = 86400000; // 24 hours

    private final AdminUserRepository adminUserRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final RefreshTokenRepository refreshTokenRepository;
    private final StringRedisTemplate redisTemplate;

    /**
     * Authenticate an admin user with email and password.
     * Returns tokens and user info on success.
     * Throws exception on invalid credentials without revealing which field was wrong.
     */
    public AdminAuthDto.AuthResponse login(AdminAuthDto.LoginRequest request) {
        // Find admin by email
        AdminUser admin = adminUserRepository.findByEmail(request.getEmail())
                .orElseThrow(() -> new InvalidCredentialsException("Invalid credentials"));

        // Check if account is active
        if (!admin.isActive()) {
            throw new InvalidCredentialsException("Invalid credentials");
        }

        // Verify password
        if (!passwordEncoder.matches(request.getPassword(), admin.getPasswordHash())) {
            throw new InvalidCredentialsException("Invalid credentials");
        }

        // Update last login
        admin.setLastLogin(Instant.now());
        adminUserRepository.save(admin);

        return generateTokenResponse(admin);
    }

    /**
     * Refresh an admin access token using a valid refresh token.
     */
    public AdminAuthDto.AuthResponse refreshToken(String refreshToken) {
        RefreshToken token = refreshTokenRepository.findByToken(refreshToken)
                .orElseThrow(() -> new InvalidTokenException("Invalid refresh token"));

        if (token.isRevoked()) {
            throw new InvalidTokenException("Refresh token has been revoked");
        }

        if (token.getExpiryDate().isBefore(Instant.now())) {
            refreshTokenRepository.delete(token);
            throw new InvalidTokenException("Refresh token has expired");
        }

        // Extract email and verify it's an admin
        String email = token.getEmail();
        AdminUser admin = adminUserRepository.findByEmail(email)
                .orElseThrow(() -> new InvalidTokenException("Admin not found"));

        if (!admin.isActive()) {
            throw new InvalidTokenException("Admin account is inactive");
        }

        // Generate new access token
        String accessToken = generateAdminToken(admin);

        return AdminAuthDto.AuthResponse.builder()
                .token(accessToken)
                .refreshToken(refreshToken)
                .user(mapToDto(admin))
                .expiresIn(ADMIN_ACCESS_TOKEN_EXPIRY_SECONDS)
                .build();
    }

    /**
     * Logout an admin by blacklisting their access token and revoking refresh token.
     */
    public void logout(String accessToken, String refreshToken) {
        // Blacklist the access token in Redis
        if (accessToken != null && !accessToken.isEmpty()) {
            blacklistToken(accessToken);
        }

        // Revoke the refresh token in database
        if (refreshToken != null && !refreshToken.isEmpty()) {
            refreshTokenRepository.findByToken(refreshToken).ifPresent(t -> {
                t.setRevoked(true);
                refreshTokenRepository.save(t);
            });
        }
    }

    /**
     * Validate an admin token and check if it's blacklisted.
     */
    public void validateToken(String token) {
        if (isTokenBlacklisted(token)) {
            throw new InvalidTokenException("Token has been revoked");
        }

        if (jwtService.isTokenExpired(token)) {
            throw new InvalidTokenException("Token has expired");
        }

        jwtService.isTokenValid(token, jwtService.extractUsername(token));
    }

    private AdminAuthDto.AuthResponse generateTokenResponse(AdminUser admin) {
        String accessToken = generateAdminToken(admin);
        String refreshToken = jwtService.generateRefreshToken(admin.getEmail());

        // Save refresh token
        saveRefreshToken(admin.getEmail(), refreshToken);

        return AdminAuthDto.AuthResponse.builder()
                .token(accessToken)
                .refreshToken(refreshToken)
                .user(mapToDto(admin))
                .expiresIn(ADMIN_ACCESS_TOKEN_EXPIRY_SECONDS)
                .build();
    }

    private String generateAdminToken(AdminUser admin) {
        Map<String, Object> claims = new HashMap<>();
        claims.put("role", admin.getRole().name());
        claims.put("permissions", admin.getPermissions());
        claims.put("adminId", admin.getId());
        claims.put("type", "admin");
        
        return jwtService.generateToken(claims, admin.getEmail());
    }

    private void saveRefreshToken(String email, String token) {
        RefreshToken refreshToken = RefreshToken.builder()
                .email(email)
                .token(token)
                .expiryDate(Instant.now().plusMillis(ADMIN_REFRESH_TOKEN_EXPIRY_MS))
                .revoked(false)
                .build();
        refreshTokenRepository.save(refreshToken);
    }

    private boolean isTokenBlacklisted(String token) {
        String key = TOKEN_BLACKLIST_PREFIX + token;
        return Boolean.TRUE.equals(redisTemplate.hasKey(key));
    }

    private void blacklistToken(String token) {
        String key = TOKEN_BLACKLIST_PREFIX + token;
        long ttlMillis = jwtService.getExpirationTime(token) - System.currentTimeMillis();
        if (ttlMillis > 0) {
            redisTemplate.opsForValue().set(key, "revoked", Duration.ofMillis(ttlMillis));
        }
    }

    private AdminAuthDto.AdminUserDto mapToDto(AdminUser admin) {
        return AdminAuthDto.AdminUserDto.builder()
                .id(admin.getId())
                .email(admin.getEmail())
                .name(admin.getName())
                .role(admin.getRole())
                .permissions(admin.getPermissions())
                .lastLogin(admin.getLastLogin() != null ? admin.getLastLogin().toString() : null)
                .createdAt(admin.getCreatedAt().toString())
                .build();
    }

    /**
     * Exception for invalid credentials - does not reveal which field was wrong.
     */
    public static class InvalidCredentialsException extends RuntimeException {
        public InvalidCredentialsException(String message) {
            super(message);
        }
    }

    /**
     * Exception for invalid or expired tokens.
     */
    public static class InvalidTokenException extends RuntimeException {
        public InvalidTokenException(String message) {
            super(message);
        }
    }
}
