package com.netflix.auth.security;

import com.netflix.auth.entity.ContentProducer;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.security.Key;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;

/**
 * JWT Token Provider for Producer authentication.
 */
@Component
public class JwtTokenProvider {

    @Value("${jwt.secret}")
    private String secretKey;

    @Value("${jwt.expiration}")
    private long jwtExpiration;

    @Value("${jwt.refresh-token.expiration}")
    private long refreshExpiration;

    public String generateProducerToken(ContentProducer producer) {
        Map<String, Object> claims = new HashMap<>();
        claims.put("type", "producer");
        claims.put("producerId", producer.getId());
        claims.put("email", producer.getEmail());
        claims.put("name", producer.getName());
        claims.put("status", producer.getStatus().name());
        
        return buildToken(claims, producer.getEmail(), jwtExpiration);
    }

    public String generateRefreshToken(String producerId) {
        Map<String, Object> claims = new HashMap<>();
        claims.put("type", "producer_refresh");
        claims.put("producerId", producerId);
        
        return buildToken(claims, producerId, refreshExpiration);
    }

    public String validateRefreshToken(String token) {
        Claims claims = extractAllClaims(token);
        
        if (!"producer_refresh".equals(claims.get("type", String.class))) {
            throw new RuntimeException("Invalid refresh token type");
        }
        
        if (isTokenExpired(token)) {
            throw new RuntimeException("Refresh token expired");
        }
        
        return claims.get("producerId", String.class);
    }

    public long getExpirationTime() {
        return jwtExpiration;
    }

    private String buildToken(Map<String, Object> claims, String subject, long expiration) {
        return Jwts.builder()
                .setClaims(claims)
                .setSubject(subject)
                .setIssuedAt(new Date(System.currentTimeMillis()))
                .setExpiration(new Date(System.currentTimeMillis() + expiration))
                .signWith(getSignInKey(), SignatureAlgorithm.HS256)
                .compact();
    }

    private boolean isTokenExpired(String token) {
        return extractExpiration(token).before(new Date());
    }

    private Date extractExpiration(String token) {
        Claims claims = extractAllClaims(token);
        return claims.getExpiration();
    }

    private Claims extractAllClaims(String token) {
        return Jwts.parserBuilder()
                .setSigningKey(getSignInKey())
                .build()
                .parseClaimsJws(token)
                .getBody();
    }

    private Key getSignInKey() {
        byte[] keyBytes = Decoders.BASE64.decode(secretKey);
        return Keys.hmacShaKeyFor(keyBytes);
    }
}
