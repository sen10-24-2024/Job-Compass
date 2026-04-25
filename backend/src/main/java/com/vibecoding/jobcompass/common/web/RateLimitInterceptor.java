package com.vibecoding.jobcompass.common.web;

import com.vibecoding.jobcompass.common.exception.RateLimitExceededException;
import com.vibecoding.jobcompass.common.security.SecurityUtils;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

import java.time.Duration;
import java.util.Optional;

@Component
public class RateLimitInterceptor implements HandlerInterceptor {

    private static final int LOGIN_WINDOW_SECONDS = 60;
    private static final int LOGIN_MAX_REQUESTS = 5;

    private static final int DIAGNOSIS_WINDOW_SECONDS = 60;
    private static final int DIAGNOSIS_MAX_REQUESTS = 3;

    private final StringRedisTemplate stringRedisTemplate;

    public RateLimitInterceptor(StringRedisTemplate stringRedisTemplate) {
        this.stringRedisTemplate = stringRedisTemplate;
    }

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) {
        String method = request.getMethod();
        String uri = request.getRequestURI();

        if ("POST".equalsIgnoreCase(method) && "/api/v1/auth/login".equals(uri)) {
            String ip = resolveClientIp(request);
            applyFixedWindowLimit("rate:login:ip:" + ip, LOGIN_WINDOW_SECONDS, LOGIN_MAX_REQUESTS);
            return true;
        }

        if ("POST".equalsIgnoreCase(method) && "/api/v1/diagnosis/tasks".equals(uri)) {
            Optional<Long> userId = SecurityUtils.getCurrentUserId();
            String key = userId
                .map(id -> "rate:diagnosis:user:" + id)
                .orElseGet(() -> "rate:diagnosis:ip:" + resolveClientIp(request));
            applyFixedWindowLimit(key, DIAGNOSIS_WINDOW_SECONDS, DIAGNOSIS_MAX_REQUESTS);
        }

        return true;
    }

    private void applyFixedWindowLimit(String key, int windowSeconds, int maxRequests) {
        Long current = stringRedisTemplate.opsForValue().increment(key);
        if (current == null) {
            return;
        }
        if (current == 1L) {
            stringRedisTemplate.expire(key, Duration.ofSeconds(windowSeconds));
        }
        if (current > maxRequests) {
            throw new RateLimitExceededException("Too many requests, please try again later", windowSeconds);
        }
    }

    private String resolveClientIp(HttpServletRequest request) {
        String forwarded = request.getHeader("X-Forwarded-For");
        if (forwarded != null && !forwarded.isBlank()) {
            int comma = forwarded.indexOf(',');
            return (comma > 0 ? forwarded.substring(0, comma) : forwarded).trim();
        }
        String realIp = request.getHeader("X-Real-IP");
        if (realIp != null && !realIp.isBlank()) {
            return realIp.trim();
        }
        String remote = request.getRemoteAddr();
        return remote == null ? "unknown" : remote;
    }
}
