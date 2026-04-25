package com.vibecoding.jobcompass.modules.auth.security;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.time.Duration;
import java.util.HexFormat;

@Service
public class TokenBlacklistService {

    private static final Logger log = LoggerFactory.getLogger(TokenBlacklistService.class);
    private static final String BLACKLIST_KEY_PREFIX = "auth:jwt:blacklist:";

    private final StringRedisTemplate stringRedisTemplate;
    private final JwtTokenService jwtTokenService;

    public TokenBlacklistService(StringRedisTemplate stringRedisTemplate, JwtTokenService jwtTokenService) {
        this.stringRedisTemplate = stringRedisTemplate;
        this.jwtTokenService = jwtTokenService;
    }

    public void blacklistToken(String token) {
        if (!StringUtils.hasText(token) || !jwtTokenService.isTokenValid(token)) {
            return;
        }

        long ttlSeconds = jwtTokenService.getRemainingSeconds(token);
        if (ttlSeconds <= 0) {
            return;
        }

        stringRedisTemplate.opsForValue().set(buildBlacklistKey(token), "1", Duration.ofSeconds(ttlSeconds));
    }

    public boolean isBlacklisted(String token) {
        if (!StringUtils.hasText(token)) {
            return false;
        }
        try {
            return Boolean.TRUE.equals(stringRedisTemplate.hasKey(buildBlacklistKey(token)));
        } catch (Exception ex) {
            log.warn("failed to check token blacklist status, fallback pass-through: {}", ex.getMessage());
            return false;
        }
    }

    private String buildBlacklistKey(String token) {
        return BLACKLIST_KEY_PREFIX + sha256Hex(token);
    }

    private String sha256Hex(String value) {
        try {
            MessageDigest messageDigest = MessageDigest.getInstance("SHA-256");
            byte[] digest = messageDigest.digest(value.getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(digest);
        } catch (NoSuchAlgorithmException ex) {
            throw new IllegalStateException("SHA-256 algorithm is unavailable", ex);
        }
    }
}
