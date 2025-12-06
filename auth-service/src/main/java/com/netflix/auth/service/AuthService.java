package com.netflix.auth.service;

import com.netflix.auth.dto.AuthDto;
import com.netflix.auth.entity.RefreshToken;
import com.netflix.auth.entity.UserCredential;
import com.netflix.auth.repository.RefreshTokenRepository;
import com.netflix.auth.repository.UserCredentialRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.time.Instant;
import java.util.List;

@Service
@RequiredArgsConstructor
public class AuthService {

    private static final String TOKEN_BLACKLIST_PREFIX = "token:blacklist:";
    private static final long ACCESS_TOKEN_EXPIRY_SECONDS = 86400; // 1 day
    
    private final UserCredentialRepository repository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final RefreshTokenRepository refreshTokenRepository;
    private final StringRedisTemplate redisTemplate;

    public String saveUser(AuthDto.AuthRequest request) {
        // Check if user already exists
        if (repository.findByEmail(request.getEmail()).isPresent()) {
            throw new RuntimeException("User with this email already exists");
        }
        
        repository.save(UserCredential.builder()
                .email(request.getEmail())
                .password(passwordEncoder.encode(request.getPassword()))
                .build());
        return "User added to the system";
    }
    
    public AuthDto.AuthResponse registerUser(AuthDto.RegisterRequest request) {
        // Check if user already exists
        if (repository.findByEmail(request.getEmail()).isPresent()) {
            throw new RuntimeException("User with this email already exists");
        }
        
        UserCredential user = repository.save(UserCredential.builder()
                .email(request.getEmail())
                .password(passwordEncoder.encode(request.getPassword()))
                .firstName(request.getFirstName())
                .lastName(request.getLastName())
                .build());
        
        return generateTokenWithUser(user);
    }

    public AuthDto.AuthResponse generateToken(String email) {
        UserCredential user = repository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));
        return generateTokenWithUser(user);
    }
    
    private AuthDto.AuthResponse generateTokenWithUser(UserCredential user) {
        String accessToken = jwtService.generateToken(user.getEmail());
        String refreshToken = jwtService.generateRefreshToken(user.getEmail());
        
        saveRefreshToken(user.getEmail(), refreshToken);
        
        AuthDto.AuthUser authUser = AuthDto.AuthUser.builder()
                .id(user.getId().toString())
                .email(user.getEmail())
                .username(user.getEmail().split("@")[0])
                .roles(List.of(user.getRole()))
                .subscriptionTier(user.getSubscriptionTier())
                .build();
        
        return AuthDto.AuthResponse.builder()
                .accessToken(accessToken)
                .refreshToken(refreshToken)
                .tokenType("Bearer")
                .expiresIn(ACCESS_TOKEN_EXPIRY_SECONDS)
                .user(authUser)
                .build();
    }

    private void saveRefreshToken(String email, String token) {
        RefreshToken refreshToken = RefreshToken.builder()
                .email(email)
                .token(token)
                .expiryDate(java.time.Instant.now().plusMillis(604800000)) // 7 days
                .revoked(false)
                .build();
        refreshTokenRepository.save(refreshToken);
    }

    public void validateToken(String token) {
        // Check if token is blacklisted
        if (isTokenBlacklisted(token)) {
            throw new TokenExpiredException("Token has been revoked");
        }
        
        // Check if token is expired
        if (jwtService.isTokenExpired(token)) {
            throw new TokenExpiredException("token_expired");
        }
        
        jwtService.isTokenValid(token, jwtService.extractUsername(token));
    }
    
    private boolean isTokenBlacklisted(String token) {
        String key = TOKEN_BLACKLIST_PREFIX + token;
        return Boolean.TRUE.equals(redisTemplate.hasKey(key));
    }
    
    private void blacklistToken(String token) {
        String key = TOKEN_BLACKLIST_PREFIX + token;
        // Get remaining TTL from token expiry
        long ttlMillis = jwtService.getExpirationTime(token) - System.currentTimeMillis();
        if (ttlMillis > 0) {
            redisTemplate.opsForValue().set(key, "revoked", Duration.ofMillis(ttlMillis));
        }
    }
    
    public static class TokenExpiredException extends RuntimeException {
        public TokenExpiredException(String message) {
            super(message);
        }
    }

    public AuthDto.AuthResponse refreshToken(String token) {
        RefreshToken refreshToken = refreshTokenRepository.findByToken(token)
                .orElseThrow(() -> new RuntimeException("Refresh token not found"));
        
        if (refreshToken.isRevoked()) {
            throw new RuntimeException("Refresh token revoked");
        }
        
        if (refreshToken.getExpiryDate().isBefore(java.time.Instant.now())) {
            refreshTokenRepository.delete(refreshToken);
            throw new RuntimeException("Refresh token expired");
        }
        
        String email = refreshToken.getEmail();
        UserCredential user = repository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));
        
        String accessToken = jwtService.generateToken(email);
        
        AuthDto.AuthUser authUser = AuthDto.AuthUser.builder()
                .id(user.getId().toString())
                .email(user.getEmail())
                .username(user.getEmail().split("@")[0])
                .roles(List.of(user.getRole()))
                .subscriptionTier(user.getSubscriptionTier())
                .build();
        
        return AuthDto.AuthResponse.builder()
                .accessToken(accessToken)
                .refreshToken(token)
                .tokenType("Bearer")
                .expiresIn(ACCESS_TOKEN_EXPIRY_SECONDS)
                .user(authUser)
                .build();
    }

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
}
