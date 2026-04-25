package com.vibecoding.jobcompass.modules.job.service;

import java.time.LocalDateTime;
import java.util.List;

public interface JobService {

    JobPageData list(JobQuery query);

    JobDetailData detail(Long jobId);

    record JobQuery(
        String keyword,
        String city,
        String jobType,
        String experienceLevel,
        Integer salaryMin,
        Integer salaryMax,
        Integer pageNo,
        Integer pageSize,
        String sortBy,
        String sortOrder
    ) {
    }

    record JobListItem(
        Long jobId,
        String title,
        String companyName,
        String city,
        String salaryRange,
        String experienceLevel,
        String sourcePlatform,
        LocalDateTime updatedAt
    ) {
    }

    record JobPageData(
        List<JobListItem> list,
        long pageNo,
        long pageSize,
        long total
    ) {
    }

    record JobDetailData(
        Long jobId,
        String title,
        String companyName,
        String city,
        String jobType,
        String employmentType,
        String experienceLevel,
        String educationRequirement,
        String salaryRange,
        List<String> skillTags,
        String jdText,
        String requirementText,
        String sourcePlatform,
        String sourceUrl,
        LocalDateTime fetchedAt,
        LocalDateTime updatedAt,
        String displayMode,
        boolean isFullTextVisible
    ) {
    }
}
