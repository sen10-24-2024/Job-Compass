package com.vibecoding.jobcompass.modules.job.controller;

import com.vibecoding.jobcompass.common.api.ApiResponse;
import com.vibecoding.jobcompass.modules.job.service.JobService;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@Validated
@RestController
@RequestMapping("/api/v1/jobs")
public class JobController {

    private final JobService jobService;

    public JobController(JobService jobService) {
        this.jobService = jobService;
    }

    @GetMapping
    public ApiResponse<JobService.JobPageData> list(
        @RequestParam(required = false) String keyword,
        @RequestParam(required = false) String city,
        @RequestParam(required = false) String jobType,
        @RequestParam(required = false) String experienceLevel,
        @RequestParam(required = false) Integer salaryMin,
        @RequestParam(required = false) Integer salaryMax,
        @RequestParam(defaultValue = "1") @Min(value = 1, message = "pageNo最小为1") Integer pageNo,
        @RequestParam(defaultValue = "20") @Min(value = 1, message = "pageSize最小为1")
        @Max(value = 100, message = "pageSize最大为100") Integer pageSize,
        @RequestParam(defaultValue = "updatedAt") String sortBy,
        @RequestParam(defaultValue = "desc") String sortOrder
    ) {
        return ApiResponse.success(
            jobService.list(new JobService.JobQuery(
                keyword,
                city,
                jobType,
                experienceLevel,
                salaryMin,
                salaryMax,
                pageNo,
                pageSize,
                sortBy,
                sortOrder
            ))
        );
    }

    @GetMapping("/{jobId}")
    public ApiResponse<JobService.JobDetailData> detail(@PathVariable Long jobId) {
        return ApiResponse.success(jobService.detail(jobId));
    }
}
