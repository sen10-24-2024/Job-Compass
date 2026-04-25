package com.vibecoding.jobcompass.modules.diagnosis.controller;

import com.vibecoding.jobcompass.common.api.ApiResponse;
import com.vibecoding.jobcompass.common.exception.BusinessException;
import com.vibecoding.jobcompass.common.security.SecurityUtils;
import com.vibecoding.jobcompass.modules.diagnosis.service.DiagnosisService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.List;

@RestController
@RequestMapping("/api/v1/diagnosis")
public class DiagnosisController {

    private final DiagnosisService diagnosisService;

    public DiagnosisController(DiagnosisService diagnosisService) {
        this.diagnosisService = diagnosisService;
    }

    @PostMapping("/tasks")
    public ApiResponse<DiagnosisService.CreateTaskResult> createTask(@Valid @RequestBody CreateTaskRequest request) {
        Long userId = SecurityUtils.getCurrentUserIdOrThrow();
        return ApiResponse.success(
            diagnosisService.createTask(
                userId,
                new DiagnosisService.CreateTaskCommand(
                    request.jobId(),
                    request.jdText(),
                    request.resumeText(),
                    request.clientRequestId()
                )
            )
        );
    }

    @GetMapping("/tasks/{taskNo}")
    public ApiResponse<DiagnosisService.TaskStatusData> taskStatus(@PathVariable String taskNo) {
        Long userId = SecurityUtils.getCurrentUserIdOrThrow();
        return ApiResponse.success(diagnosisService.taskStatus(userId, taskNo));
    }

    @PostMapping("/tasks/{taskNo}/cancel")
    public ApiResponse<Void> cancelTask(@PathVariable String taskNo) {
        Long userId = SecurityUtils.getCurrentUserIdOrThrow();
        diagnosisService.cancelTask(userId, taskNo);
        return ApiResponse.success();
    }

    @PostMapping("/tasks/{taskNo}/retry")
    public ApiResponse<DiagnosisService.RetryTaskResult> retryTask(@PathVariable String taskNo) {
        Long userId = SecurityUtils.getCurrentUserIdOrThrow();
        return ApiResponse.success(diagnosisService.retryTask(userId, taskNo));
    }

    @GetMapping("/reports")
    public ApiResponse<DiagnosisService.ReportPageData> listReports(
        @RequestParam(defaultValue = "1") Integer pageNo,
        @RequestParam(defaultValue = "20") Integer pageSize,
        @RequestParam(required = false) String startDate,
        @RequestParam(required = false) String endDate,
        @RequestParam(required = false) String jobType
    ) {
        Long userId = SecurityUtils.getCurrentUserIdOrThrow();
        return ApiResponse.success(
            diagnosisService.listReports(
                userId,
                new DiagnosisService.ReportQuery(
                    pageNo,
                    pageSize,
                    parseLocalDate(startDate, "startDate"),
                    parseLocalDate(endDate, "endDate"),
                    jobType
                )
            )
        );
    }

    @GetMapping("/reports/{reportId}")
    public ApiResponse<DiagnosisService.ReportDetailData> reportDetail(@PathVariable Long reportId) {
        Long userId = SecurityUtils.getCurrentUserIdOrThrow();
        return ApiResponse.success(diagnosisService.reportDetail(userId, reportId));
    }

    @DeleteMapping("/reports/{reportId}")
    public ApiResponse<Void> deleteReport(@PathVariable Long reportId) {
        Long userId = SecurityUtils.getCurrentUserIdOrThrow();
        diagnosisService.deleteReport(userId, reportId);
        return ApiResponse.success();
    }

    @GetMapping("/reports/{reportId}/action-plan")
    public ApiResponse<List<DiagnosisService.ActionPlanItemData>> actionPlan(@PathVariable Long reportId) {
        Long userId = SecurityUtils.getCurrentUserIdOrThrow();
        return ApiResponse.success(diagnosisService.actionPlan(userId, reportId));
    }

    @PatchMapping("/reports/{reportId}/action-plan/{itemId}")
    public ApiResponse<DiagnosisService.ActionPlanItemData> updateActionStatus(
        @PathVariable Long reportId,
        @PathVariable Long itemId,
        @Valid @RequestBody ActionStatusRequest request
    ) {
        Long userId = SecurityUtils.getCurrentUserIdOrThrow();
        return ApiResponse.success(diagnosisService.updateActionStatus(userId, reportId, itemId, request.status()));
    }

    private LocalDate parseLocalDate(String value, String fieldName) {
        if (value == null || value.isBlank()) {
            return null;
        }
        try {
            return LocalDate.parse(value.trim());
        } catch (DateTimeParseException ex) {
            throw new BusinessException("A0400", fieldName + " 格式必须为 yyyy-MM-dd");
        }
    }

    public record CreateTaskRequest(
        Long jobId,
        String jdText,
        @NotBlank(message = "resumeText不能为空")
        @Size(min = 30, message = "resumeText长度过短")
        String resumeText,
        String clientRequestId
    ) {
    }

    public record ActionStatusRequest(
        @NotNull(message = "status不能为空")
        Integer status
    ) {
    }
}
