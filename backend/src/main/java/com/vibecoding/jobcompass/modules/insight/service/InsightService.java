package com.vibecoding.jobcompass.modules.insight.service;

import java.time.LocalDateTime;
import java.util.List;

public interface InsightService {

    SkillsHeatData skillsHeat(String city, String jobType, String experienceLevel, String timeRange);

    SalaryDistributionData salaryDistribution(String city, String jobType, String experienceLevel, String timeRange);

    JobTrendData jobTrend(String city, String jobType, String experienceLevel, String timeRange, String granularity);

    record SkillsHeatData(
        LocalDateTime updatedAt,
        String city,
        String jobType,
        List<SkillHeatItem> items
    ) {
    }

    record SkillHeatItem(
        String skillName,
        double heatValue,
        long count
    ) {
    }

    record SalaryDistributionData(
        String city,
        String jobType,
        List<SalaryBucket> buckets
    ) {
    }

    record SalaryBucket(
        String range,
        long count
    ) {
    }

    record JobTrendData(
        String city,
        String jobType,
        String granularity,
        List<TrendPoint> points
    ) {
    }

    record TrendPoint(
        String period,
        long count
    ) {
    }
}
