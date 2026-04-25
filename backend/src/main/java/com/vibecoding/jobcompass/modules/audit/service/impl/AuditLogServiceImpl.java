package com.vibecoding.jobcompass.modules.audit.service.impl;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.vibecoding.jobcompass.common.security.SecurityUtils;
import com.vibecoding.jobcompass.common.web.RequestIdContext;
import com.vibecoding.jobcompass.modules.audit.entity.AuditLogEntity;
import com.vibecoding.jobcompass.modules.audit.mapper.AuditLogMapper;
import com.vibecoding.jobcompass.modules.audit.service.AuditLogService;
import jakarta.servlet.http.HttpServletRequest;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.web.context.request.RequestAttributes;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import java.util.Optional;

@Service
public class AuditLogServiceImpl implements AuditLogService {

    private static final Logger log = LoggerFactory.getLogger(AuditLogServiceImpl.class);

    private final AuditLogMapper auditLogMapper;
    private final ObjectMapper objectMapper;

    public AuditLogServiceImpl(AuditLogMapper auditLogMapper, ObjectMapper objectMapper) {
        this.auditLogMapper = auditLogMapper;
        this.objectMapper = objectMapper;
    }

    @Override
    public void record(String actionType, String targetType, String targetId, String resultCode, Object detail) {
        try {
            AuditLogEntity entity = new AuditLogEntity();
            entity.setUserId(SecurityUtils.getCurrentUserId().orElse(null));
            entity.setActionType(actionType);
            entity.setTargetType(targetType);
            entity.setTargetId(targetId);
            entity.setResultCode(resultCode);
            entity.setRequestId(RequestIdContext.getRequestId());

            Optional<HttpServletRequest> requestOpt = currentRequest();
            requestOpt.ifPresent(request -> {
                entity.setIpAddress(resolveClientIp(request));
                entity.setUserAgent(request.getHeader("User-Agent"));
            });

            entity.setDetailJson(toJson(detail));
            auditLogMapper.insert(entity);
        } catch (Exception ex) {
            log.warn("audit log insert failed: {}", ex.getMessage());
        }
    }

    private Optional<HttpServletRequest> currentRequest() {
        RequestAttributes attributes = RequestContextHolder.getRequestAttributes();
        if (attributes instanceof ServletRequestAttributes servletRequestAttributes) {
            return Optional.ofNullable(servletRequestAttributes.getRequest());
        }
        return Optional.empty();
    }

    private String toJson(Object detail) {
        if (detail == null) {
            return null;
        }
        try {
            return objectMapper.writeValueAsString(detail);
        } catch (JsonProcessingException ex) {
            return "{\"message\":\"detail serialize failed\"}";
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
        return request.getRemoteAddr();
    }
}
