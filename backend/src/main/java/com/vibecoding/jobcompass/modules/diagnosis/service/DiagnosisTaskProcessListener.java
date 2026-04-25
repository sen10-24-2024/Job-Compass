package com.vibecoding.jobcompass.modules.diagnosis.service;

import com.vibecoding.jobcompass.modules.diagnosis.service.impl.DiagnosisServiceImpl;
import org.springframework.context.event.EventListener;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;

@Component
public class DiagnosisTaskProcessListener {

    private final DiagnosisServiceImpl diagnosisService;

    public DiagnosisTaskProcessListener(DiagnosisServiceImpl diagnosisService) {
        this.diagnosisService = diagnosisService;
    }

    @Async("diagnosisExecutor")
    @EventListener
    public void onTaskCreated(DiagnosisTaskProcessEvent event) {
        diagnosisService.processTaskAsync(event.taskId());
    }
}
