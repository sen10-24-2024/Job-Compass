package com.vibecoding.jobcompass.modules.insight.controller;

import com.vibecoding.jobcompass.common.api.ApiResponse;
import com.vibecoding.jobcompass.modules.insight.service.InsightService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/insights")
public class InsightController {

    private final InsightService insightService;

    public InsightController(InsightService insightService) {
        this.insightService = insightService;
    }

    @GetMapping("/skills-heat")
    public ApiResponse<InsightService.SkillsHeatData> skillsHeat(
        @RequestParam(required = false) String city,
        @RequestParam(required = false) String jobType,
        @RequestParam(required = false) String experienceLevel,
        @RequestParam(required = false) String timeRange
    ) {
        return ApiResponse.success(insightService.skillsHeat(city, jobType, experienceLevel, timeRange));
    }

    @GetMapping("/salary-distribution")
    public ApiResponse<InsightService.SalaryDistributionData> salaryDistribution(
        @RequestParam(required = false) String city,
        @RequestParam(required = false) String jobType,
        @RequestParam(required = false) String experienceLevel,
        @RequestParam(required = false) String timeRange
    ) {
        return ApiResponse.success(insightService.salaryDistribution(city, jobType, experienceLevel, timeRange));
    }

    @GetMapping("/job-trend")
    public ApiResponse<InsightService.JobTrendData> jobTrend(
        @RequestParam(required = false) String city,
        @RequestParam(required = false) String jobType,
        @RequestParam(required = false) String experienceLevel,
        @RequestParam(required = false) String timeRange,
        @RequestParam(defaultValue = "week") String granularity
    ) {
        return ApiResponse.success(insightService.jobTrend(city, jobType, experienceLevel, timeRange, granularity));
    }
}
