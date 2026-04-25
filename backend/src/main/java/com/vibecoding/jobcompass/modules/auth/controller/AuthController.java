package com.vibecoding.jobcompass.modules.auth.controller;

import com.vibecoding.jobcompass.common.api.ApiResponse;
import com.vibecoding.jobcompass.common.exception.BusinessException;
import com.vibecoding.jobcompass.common.security.SecurityUtils;
import com.vibecoding.jobcompass.modules.audit.service.AuditLogService;
import com.vibecoding.jobcompass.modules.auth.security.JwtTokenService;
import com.vibecoding.jobcompass.modules.auth.security.TokenBlacklistService;
import com.vibecoding.jobcompass.modules.user.entity.UserEntity;
import com.vibecoding.jobcompass.modules.user.service.UserService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpHeaders;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;

@RestController
@RequestMapping("/api/v1/auth")
public class AuthController {

    private static final Logger log = LoggerFactory.getLogger(AuthController.class);

    private final UserService userService;
    private final JwtTokenService jwtTokenService;
    private final TokenBlacklistService tokenBlacklistService;
    private final AuditLogService auditLogService;

    public AuthController(
        UserService userService,
        JwtTokenService jwtTokenService,
        TokenBlacklistService tokenBlacklistService,
        AuditLogService auditLogService
    ) {
        this.userService = userService;
        this.jwtTokenService = jwtTokenService;
        this.tokenBlacklistService = tokenBlacklistService;
        this.auditLogService = auditLogService;
    }

    @PostMapping("/register")
    public ApiResponse<Map<String, Object>> register(@Valid @RequestBody RegisterRequest request) {
        if (!request.agreePolicy()) {
            throw new BusinessException("B1001", "Please agree to policy before registration");
        }
        Long userId = userService.register(request.phone(), request.password(), request.nickname());
        auditLogService.record("REGISTER", "USER", String.valueOf(userId), "0", Map.of("phone", request.phone()));
        return ApiResponse.success(Map.of("userId", userId));
    }

    @PostMapping("/login")
    public ApiResponse<LoginResponse> login(@Valid @RequestBody LoginRequest request) {
        try {
            UserEntity user = userService.authenticate(request.phone(), request.password());
            userService.updateLastLoginTime(user.getId(), LocalDateTime.now());

            String accessToken = jwtTokenService.createAccessToken(user.getId(), user.getPhone(), parseRoles(user.getRole()));
            LoginResponse response = new LoginResponse(
                accessToken,
                "Bearer",
                jwtTokenService.getExpireSeconds(),
                new UserInfo(user.getId(), user.getPhone(), Objects.requireNonNullElse(user.getNickname(), ""))
            );
            auditLogService.record("LOGIN", "USER", String.valueOf(user.getId()), "0", Map.of("phone", user.getPhone()));
            log.info("operation:{} user:{} result:{}", "LOGIN", user.getId(), "SUCCESS");
            return ApiResponse.success(response);
        } catch (BusinessException ex) {
            auditLogService.record("LOGIN", "USER", request.phone(), ex.getCode(), Map.of("phone", request.phone()));
            throw ex;
        }
    }

    @PostMapping("/logout")
    public ApiResponse<Void> logout(HttpServletRequest request) {
        String token = resolveToken(request.getHeader(HttpHeaders.AUTHORIZATION));
        tokenBlacklistService.blacklistToken(token);
        SecurityUtils.getCurrentUserId().ifPresent(userId -> {
            auditLogService.record("LOGOUT", "USER", String.valueOf(userId), "0", null);
            log.info("operation:{} user:{} result:{}", "LOGOUT", userId, "SUCCESS");
        });
        return ApiResponse.success();
    }

    @GetMapping("/me")
    public ApiResponse<Map<String, Object>> me() {
        Long userId = SecurityUtils.getCurrentUserIdOrThrow();
        UserEntity user = userService.getByIdOrThrow(userId);
        return ApiResponse.success(Map.of(
            "userId", user.getId(),
            "phone", user.getPhone(),
            "nickname", Objects.requireNonNullElse(user.getNickname(), ""),
            "careerStage", Objects.requireNonNullElse(user.getCareerStage(), 0)
        ));
    }

    private String resolveToken(String authHeader) {
        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            throw new BusinessException("A0401", "Unauthorized or token expired");
        }
        return authHeader.substring(7);
    }

    private List<String> parseRoles(String roleText) {
        if (!StringUtils.hasText(roleText)) {
            return List.of("ROLE_USER");
        }
        List<String> roles = new ArrayList<>();
        for (String part : roleText.split(",")) {
            String role = part == null ? "" : part.trim();
            if (!StringUtils.hasText(role)) {
                continue;
            }
            String normalized = role.toUpperCase(Locale.ROOT);
            if (!normalized.startsWith("ROLE_")) {
                normalized = "ROLE_" + normalized;
            }
            roles.add(normalized);
        }
        if (roles.isEmpty()) {
            roles.add("ROLE_USER");
        }
        return List.copyOf(roles);
    }

    public record RegisterRequest(
        @NotBlank(message = "Phone is required")
        @Pattern(regexp = "^1\\d{10}$", message = "Phone format is invalid")
        String phone,
        @NotBlank(message = "Password is required")
        @Size(min = 8, max = 64, message = "Password length must be between 8 and 64")
        String password,
        @NotBlank(message = "Nickname is required")
        @Size(max = 64, message = "Nickname length must be <= 64")
        String nickname,
        boolean agreePolicy
    ) {
    }

    public record LoginRequest(
        @NotBlank(message = "Phone is required")
        @Pattern(regexp = "^1\\d{10}$", message = "Phone format is invalid")
        String phone,
        @NotBlank(message = "Password is required")
        String password
    ) {
    }

    public record LoginResponse(
        String accessToken,
        String tokenType,
        long expiresIn,
        UserInfo userInfo
    ) {
    }

    public record UserInfo(
        Long userId,
        String phone,
        String nickname
    ) {
    }
}