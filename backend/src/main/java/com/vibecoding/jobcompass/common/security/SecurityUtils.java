package com.vibecoding.jobcompass.common.security;

import com.vibecoding.jobcompass.common.exception.BusinessException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;

import java.util.Optional;

public final class SecurityUtils {

    private SecurityUtils() {
    }

    public static Optional<Long> getCurrentUserId() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || !authentication.isAuthenticated()) {
            return Optional.empty();
        }

        Object principal = authentication.getPrincipal();
        if (principal instanceof Long userId) {
            return Optional.of(userId);
        }
        if (principal instanceof String principalText) {
            if ("anonymousUser".equalsIgnoreCase(principalText)) {
                return Optional.empty();
            }
            try {
                return Optional.of(Long.parseLong(principalText));
            } catch (NumberFormatException ex) {
                return Optional.empty();
            }
        }
        return Optional.empty();
    }

    public static Long getCurrentUserIdOrThrow() {
        return getCurrentUserId()
            .orElseThrow(() -> new BusinessException("A0401", "未认证或登录已过期"));
    }
}
