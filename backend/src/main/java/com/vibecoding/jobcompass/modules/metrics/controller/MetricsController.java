package com.vibecoding.jobcompass.modules.metrics.controller;

import com.vibecoding.jobcompass.common.api.ApiResponse;
import com.vibecoding.jobcompass.common.exception.BusinessException;
import com.vibecoding.jobcompass.modules.metrics.service.MetricsService;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;
import java.time.format.DateTimeParseException;

@RestController
@RequestMapping("/api/v1/metrics")
public class MetricsController {

    private final MetricsService metricsService;

    public MetricsController(MetricsService metricsService) {
        this.metricsService = metricsService;
    }

    @GetMapping("/diagnosis-completion")
    @PreAuthorize("hasRole('ADMIN')")
    public ApiResponse<MetricsService.DiagnosisCompletionData> diagnosisCompletion(
        @RequestParam(required = false) String startDate,
        @RequestParam(required = false) String endDate
    ) {
        return ApiResponse.success(
            metricsService.diagnosisCompletion(parseDate(startDate, "startDate"), parseDate(endDate, "endDate"))
        );
    }

    @GetMapping("/export")
    @PreAuthorize("hasRole('ADMIN')")
    public ApiResponse<MetricsService.ExportResult> export(
        @RequestParam(required = false) String startDate,
        @RequestParam(required = false) String endDate,
        @RequestParam(defaultValue = "csv") String format
    ) {
        return ApiResponse.success(
            metricsService.export(parseDate(startDate, "startDate"), parseDate(endDate, "endDate"), format)
        );
    }

    private LocalDate parseDate(String value, String fieldName) {
        if (value == null || value.isBlank()) {
            return null;
        }
        try {
            return LocalDate.parse(value.trim());
        } catch (DateTimeParseException ex) {
            throw new BusinessException("A0400", fieldName + " 格式必须为 yyyy-MM-dd");
        }
    }
}
