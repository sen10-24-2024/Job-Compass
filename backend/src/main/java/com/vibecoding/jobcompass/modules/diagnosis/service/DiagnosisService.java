package com.vibecoding.jobcompass.modules.diagnosis.service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

public interface DiagnosisService {

    CreateTaskResult createTask(Long userId, CreateTaskCommand command);

    TaskStatusData taskStatus(Long userId, String taskNo);

    void cancelTask(Long userId, String taskNo);

    RetryTaskResult retryTask(Long userId, String taskNo);

    ReportPageData listReports(Long userId, ReportQuery query);

    ReportDetailData reportDetail(Long userId, Long reportId);

    void deleteReport(Long userId, Long reportId);

    List<ActionPlanItemData> actionPlan(Long userId, Long reportId);

    ActionPlanItemData updateActionStatus(Long userId, Long reportId, Long itemId, Integer status);

    record CreateTaskCommand(
        Long jobId,
        String jdText,
        String resumeText,
        String clientRequestId
    ) {
    }

    record CreateTaskResult(
        String taskNo,
        String status,
        Integer estimatedWaitSeconds
    ) {
    }

    record TaskStatusData(
        String taskNo,
        String status,
        String currentStage,
        Integer progressPercent,
        Long reportId,
        String errorCode,
        String errorMessage
    ) {
    }

    record RetryTaskResult(
        String taskNo,
        String status
    ) {
    }

    record ReportQuery(
        Integer pageNo,
        Integer pageSize,
        LocalDate startDate,
        LocalDate endDate,
        String jobType
    ) {
    }

    record ReportListItem(
        Long reportId,
        String taskNo,
        BigDecimal overallScore,
        String matchLevel,
        LocalDateTime createdAt
    ) {
    }

    record ReportPageData(
        List<ReportListItem> list,
        long pageNo,
        long pageSize,
        long total
    ) {
    }

    record ReportDetailData(
        Long reportId,
        String taskNo,
        Map<String, BigDecimal> scores,
        Object dynamicWeights,
        Object evidenceChain,
        Object gapItems,
        Object recommendations,
        List<ActionPlanItemData> actionPlan,
        String summaryText,
        String matchLevel,
        LocalDateTime generatedAt
    ) {
    }

    record ActionPlanItemData(
        Long itemId,
        Integer dayNo,
        Integer priorityLevel,
        String taskTitle,
        String taskDetail,
        Integer estimatedMinutes,
        String evidenceRef,
        String acceptanceCriteria,
        Integer status,
        Integer sortOrder
    ) {
    }
}
