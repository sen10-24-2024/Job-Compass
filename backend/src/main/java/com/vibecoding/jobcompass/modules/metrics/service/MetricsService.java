package com.vibecoding.jobcompass.modules.metrics.service;

import java.math.BigDecimal;
import java.time.LocalDate;

public interface MetricsService {

    DiagnosisCompletionData diagnosisCompletion(LocalDate startDate, LocalDate endDate);

    ExportResult export(LocalDate startDate, LocalDate endDate, String format);

    record DiagnosisCompletionData(
        String startDate,
        String endDate,
        long submittedCount,
        long completedCount,
        BigDecimal completionRate
    ) {
    }

    record ExportResult(
        String startDate,
        String endDate,
        String format,
        String fileName,
        String downloadUrl
    ) {
    }
}
