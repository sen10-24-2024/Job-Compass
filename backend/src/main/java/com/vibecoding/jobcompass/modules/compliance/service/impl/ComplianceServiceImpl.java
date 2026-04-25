package com.vibecoding.jobcompass.modules.compliance.service.impl;

import com.vibecoding.jobcompass.common.exception.BusinessException;
import com.vibecoding.jobcompass.modules.audit.service.AuditLogService;
import com.vibecoding.jobcompass.modules.compliance.service.ComplianceService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.Set;

@Service
public class ComplianceServiceImpl implements ComplianceService {

    private static final Logger log = LoggerFactory.getLogger(ComplianceServiceImpl.class);

    private static final String KEY_MODE = "compliance:display_mode:mode";
    private static final String KEY_ALLOW_SOURCE_JUMP = "compliance:display_mode:allow_source_jump";

    private static final String DEFAULT_MODE = "PRODUCTION";
    private static final boolean DEFAULT_ALLOW_SOURCE_JUMP = true;
    private static final Set<String> ALLOWED_MODES = Set.of("PRODUCTION", "DEMO", "SANITIZED");

    private final StringRedisTemplate stringRedisTemplate;
    private final AuditLogService auditLogService;

    private volatile String localMode = DEFAULT_MODE;
    private volatile boolean localAllowSourceJump = DEFAULT_ALLOW_SOURCE_JUMP;

    public ComplianceServiceImpl(StringRedisTemplate stringRedisTemplate, AuditLogService auditLogService) {
        this.stringRedisTemplate = stringRedisTemplate;
        this.auditLogService = auditLogService;
    }

    @Override
    public DisplayModeData getDisplayMode() {
        try {
            String mode = stringRedisTemplate.opsForValue().get(KEY_MODE);
            String allowSourceJumpText = stringRedisTemplate.opsForValue().get(KEY_ALLOW_SOURCE_JUMP);
            boolean allowSourceJump = allowSourceJumpText == null
                ? DEFAULT_ALLOW_SOURCE_JUMP
                : Boolean.parseBoolean(allowSourceJumpText);
            String finalMode = StringUtils.hasText(mode) ? mode : DEFAULT_MODE;

            localMode = finalMode;
            localAllowSourceJump = allowSourceJump;
            return new DisplayModeData(finalMode, allowSourceJump);
        } catch (Exception ex) {
            log.warn("failed to read compliance mode from redis, fallback to local cache: {}", ex.getMessage());
            return new DisplayModeData(localMode, localAllowSourceJump);
        }
    }

    @Override
    public DisplayModeData updateDisplayMode(Long operatorUserId, UpdateDisplayModeCommand command) {
        String mode = command.mode() == null ? "" : command.mode().trim().toUpperCase();
        if (!ALLOWED_MODES.contains(mode)) {
            throw new BusinessException("A0400", "mode must be one of: PRODUCTION/DEMO/SANITIZED");
        }

        localMode = mode;
        localAllowSourceJump = command.allowSourceJump();
        try {
            stringRedisTemplate.opsForValue().set(KEY_MODE, mode);
            stringRedisTemplate.opsForValue().set(KEY_ALLOW_SOURCE_JUMP, String.valueOf(command.allowSourceJump()));
        } catch (Exception ex) {
            log.warn("failed to persist compliance mode to redis, continue with local cache: {}", ex.getMessage());
        }

        auditLogService.record(
            "UPDATE_COMPLIANCE_DISPLAY_MODE",
            "COMPLIANCE",
            "display-mode",
            "0",
            new DisplayModeData(mode, command.allowSourceJump())
        );
        log.info("operation:{} user:{} result:{}", "UPDATE_COMPLIANCE_DISPLAY_MODE", operatorUserId, "SUCCESS");
        return new DisplayModeData(mode, command.allowSourceJump());
    }
}