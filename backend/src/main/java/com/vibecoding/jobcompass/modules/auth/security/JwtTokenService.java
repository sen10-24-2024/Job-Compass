package com.vibecoding.jobcompass.modules.auth.security;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.Arrays;
import java.util.Date;
import java.util.List;

@Service
public class JwtTokenService {

    @Value("${jwt.secret}")
    private String secret;

    @Value("${jwt.expire-seconds}")
    private long expireSeconds;

    @Value("${jwt.issuer}")
    private String issuer;

    public String createAccessToken(Long userId, String phone, List<String> roles) {
        Instant now = Instant.now();
        Instant expiration = now.plusSeconds(expireSeconds);

        return Jwts.builder()
            .subject(String.valueOf(userId))
            .issuer(issuer)
            .issuedAt(Date.from(now))
            .expiration(Date.from(expiration))
            .claim("phone", phone)
            .claim("roles", roles)
            .signWith(getSecretKey())
            .compact();
    }

    public Claims parseToken(String token) {
        return Jwts.parser()
            .verifyWith(getSecretKey())
            .build()
            .parseSignedClaims(token)
            .getPayload();
    }

    public boolean isTokenValid(String token) {
        try {
            parseToken(token);
            return true;
        } catch (Exception ex) {
            return false;
        }
    }

    public long getExpireSeconds() {
        return expireSeconds;
    }

    public long getRemainingSeconds(String token) {
        Claims claims = parseToken(token);
        long remaining = (claims.getExpiration().getTime() - System.currentTimeMillis()) / 1000;
        return Math.max(remaining, 0);
    }

    private SecretKey getSecretKey() {
        byte[] keyBytes = secret.getBytes(StandardCharsets.UTF_8);
        if (keyBytes.length < 32) {
            keyBytes = Arrays.copyOf(keyBytes, 32);
        }
        return Keys.hmacShaKeyFor(keyBytes);
    }
}
