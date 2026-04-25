package com.vibecoding.jobcompass.modules.audit.service;

public interface AuditLogService {

    void record(String actionType, String targetType, String targetId, String resultCode, Object detail);
}
