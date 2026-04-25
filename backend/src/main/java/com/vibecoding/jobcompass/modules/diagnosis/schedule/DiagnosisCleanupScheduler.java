package com.vibecoding.jobcompass.modules.diagnosis.schedule;

import com.vibecoding.jobcompass.modules.diagnosis.service.impl.DiagnosisServiceImpl;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
public class DiagnosisCleanupScheduler {

    private static final Logger log = LoggerFactory.getLogger(DiagnosisCleanupScheduler.class);

    private final DiagnosisServiceImpl diagnosisService;

    public DiagnosisCleanupScheduler(DiagnosisServiceImpl diagnosisService) {
        this.diagnosisService = diagnosisService;
    }

    @Scheduled(cron = "${diagnosis.cleanup.cron:0 0 3 * * ?}")
    public void cleanupExpiredResumeText() {
        int rows = diagnosisService.cleanupExpiredResumeText();
        if (rows > 0) {
            log.info("cleanup expired resume text rows={}", rows);
        }
    }
}
