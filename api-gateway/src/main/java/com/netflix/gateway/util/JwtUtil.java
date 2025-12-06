package com.netflix.gateway.util;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.security.Key;
import java.util.List;

@Component
public class JwtUtil {

    @Value("${jwt.secret}")
    private String secret;

    public void validateToken(final String token) {
        Jwts.parserBuilder().setSigningKey(getSignKey()).build().parseClaimsJws(token);
    }

    /**
     * Extract all claims from a JWT token.
     * @param token the JWT token
     * @return the claims
     */
    public Claims extractAllClaims(String token) {
        return Jwts.parserBuilder()
                .setSigningKey(getSignKey())
                .build()
                .parseClaimsJws(token)
                .getBody();
    }

    /**
     * Check if a token is an admin token.
     * @param token the JWT token
     * @return true if the token is an admin token
     */
    public boolean isAdminToken(String token) {
        Claims claims = extractAllClaims(token);
        return "admin".equals(claims.get("type", String.class));
    }

    /**
     * Extract the admin role from a token.
     * @param token the JWT token
     * @return the admin role or null if not an admin token
     */
    public String extractAdminRole(String token) {
        Claims claims = extractAllClaims(token);
        return claims.get("role", String.class);
    }

    /**
     * Extract admin permissions from a token.
     * @param token the JWT token
     * @return list of permissions or empty list if not an admin token
     */
    @SuppressWarnings("unchecked")
    public List<String> extractAdminPermissions(String token) {
        Claims claims = extractAllClaims(token);
        Object permissions = claims.get("permissions");
        if (permissions instanceof List) {
            return (List<String>) permissions;
        }
        return List.of();
    }

    /**
     * Extract the subject (username/email) from a token.
     * @param token the JWT token
     * @return the subject
     */
    public String extractSubject(String token) {
        Claims claims = extractAllClaims(token);
        return claims.getSubject();
    }

    /**
     * Check if a token is a producer token.
     * @param token the JWT token
     * @return true if the token is a producer token
     */
    public boolean isProducerToken(String token) {
        Claims claims = extractAllClaims(token);
        return "producer".equals(claims.get("type", String.class));
    }

    /**
     * Check if the producer is verified.
     * @param token the JWT token
     * @return true if the producer is verified
     */
    public boolean isProducerVerified(String token) {
        Claims claims = extractAllClaims(token);
        String status = claims.get("status", String.class);
        return "VERIFIED".equals(status);
    }

    /**
     * Extract the producer status from a token.
     * @param token the JWT token
     * @return the producer status
     */
    public String extractProducerStatus(String token) {
        Claims claims = extractAllClaims(token);
        return claims.get("status", String.class);
    }

    private Key getSignKey() {
        byte[] keyBytes = Decoders.BASE64.decode(secret);
        return Keys.hmacShaKeyFor(keyBytes);
    }
}
