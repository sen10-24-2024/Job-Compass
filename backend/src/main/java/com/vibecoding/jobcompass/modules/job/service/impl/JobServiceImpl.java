package com.vibecoding.jobcompass.modules.job.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.vibecoding.jobcompass.common.paging.PageParamUtils;
import com.vibecoding.jobcompass.common.exception.BusinessException;
import com.vibecoding.jobcompass.modules.compliance.service.ComplianceService;
import com.vibecoding.jobcompass.modules.job.entity.CompanyEntity;
import com.vibecoding.jobcompass.modules.job.entity.JobEntity;
import com.vibecoding.jobcompass.modules.job.mapper.CompanyMapper;
import com.vibecoding.jobcompass.modules.job.mapper.JobMapper;
import com.vibecoding.jobcompass.modules.job.service.JobService;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.Arrays;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;

@Service
public class JobServiceImpl implements JobService {

    private final JobMapper jobMapper;
    private final CompanyMapper companyMapper;
    private final ComplianceService complianceService;

    public JobServiceImpl(JobMapper jobMapper, CompanyMapper companyMapper, ComplianceService complianceService) {
        this.jobMapper = jobMapper;
        this.companyMapper = companyMapper;
        this.complianceService = complianceService;
    }

    @Override
    public JobPageData list(JobQuery query) {
        int pageNo = PageParamUtils.normalizePageNo(query.pageNo());
        int pageSize = PageParamUtils.normalizePageSize(query.pageSize());

        Page<JobEntity> pageRequest = Page.of(pageNo, pageSize);
        LambdaQueryWrapper<JobEntity> wrapper = buildListQueryWrapper(query);

        Page<JobEntity> pageResult = jobMapper.selectPage(pageRequest, wrapper);
        Map<Long, String> companyNameMap = loadCompanyNameMap(pageResult.getRecords());

        List<JobListItem> list = pageResult.getRecords()
            .stream()
            .map(job -> new JobListItem(
                job.getId(),
                job.getTitle(),
                companyNameMap.getOrDefault(job.getCompanyId(), ""),
                job.getCity(),
                formatSalaryRange(job.getSalaryMin(), job.getSalaryMax(), job.getIsSalaryNegotiable()),
                job.getExperienceLevel(),
                job.getSourcePlatform(),
                job.getUpdatedAt()
            ))
            .toList();

        return new JobPageData(list, pageResult.getCurrent(), pageResult.getSize(), pageResult.getTotal());
    }

    @Override
    public JobDetailData detail(Long jobId) {
        JobEntity jobEntity = jobMapper.selectById(jobId);
        if (jobEntity == null || !Objects.equals(jobEntity.getSourceStatus(), 1)) {
            throw new BusinessException("A0404", "Job not found");
        }

        String companyName = "";
        if (jobEntity.getCompanyId() != null) {
            CompanyEntity companyEntity = companyMapper.selectById(jobEntity.getCompanyId());
            if (companyEntity != null) {
                companyName = companyEntity.getCompanyName();
            }
        }

        ComplianceService.DisplayModeData displayModeData = complianceService.getDisplayMode();
        boolean fullTextVisible = "PRODUCTION".equalsIgnoreCase(displayModeData.mode());
        String sourceUrl = displayModeData.allowSourceJump() ? jobEntity.getSourceUrl() : "";

        return new JobDetailData(
            jobEntity.getId(),
            jobEntity.getTitle(),
            companyName,
            jobEntity.getCity(),
            jobEntity.getJobType(),
            jobEntity.getEmploymentType(),
            jobEntity.getExperienceLevel(),
            jobEntity.getEducationRequirement(),
            formatSalaryRange(jobEntity.getSalaryMin(), jobEntity.getSalaryMax(), jobEntity.getIsSalaryNegotiable()),
            parseSkillTags(jobEntity.getSkillTagsText()),
            fullTextVisible ? Objects.toString(jobEntity.getJdText(), "") : "",
            fullTextVisible ? Objects.toString(jobEntity.getRequirementText(), "") : "",
            jobEntity.getSourcePlatform(),
            sourceUrl,
            jobEntity.getFetchedAt(),
            jobEntity.getUpdatedAt(),
            displayModeData.mode(),
            fullTextVisible
        );
    }

    private LambdaQueryWrapper<JobEntity> buildListQueryWrapper(JobQuery query) {
        LambdaQueryWrapper<JobEntity> wrapper = Wrappers.lambdaQuery();
        wrapper.eq(JobEntity::getSourceStatus, 1);

        if (StringUtils.hasText(query.keyword())) {
            String keyword = query.keyword().trim();
            wrapper.and(w -> w
                .like(JobEntity::getTitle, keyword)
                .or()
                .like(JobEntity::getSkillTagsText, keyword)
            );
        }
        if (StringUtils.hasText(query.city())) {
            wrapper.eq(JobEntity::getCity, query.city().trim());
        }
        if (StringUtils.hasText(query.jobType())) {
            wrapper.eq(JobEntity::getJobType, query.jobType().trim());
        }
        if (StringUtils.hasText(query.experienceLevel())) {
            wrapper.eq(JobEntity::getExperienceLevel, query.experienceLevel().trim());
        }
        if (query.salaryMin() != null) {
            wrapper.ge(JobEntity::getSalaryMax, query.salaryMin());
        }
        if (query.salaryMax() != null) {
            wrapper.le(JobEntity::getSalaryMin, query.salaryMax());
        }

        applySort(wrapper, query.sortBy(), query.sortOrder());
        wrapper.select(
            JobEntity::getId,
            JobEntity::getTitle,
            JobEntity::getCompanyId,
            JobEntity::getCity,
            JobEntity::getSalaryMin,
            JobEntity::getSalaryMax,
            JobEntity::getIsSalaryNegotiable,
            JobEntity::getExperienceLevel,
            JobEntity::getSourcePlatform,
            JobEntity::getUpdatedAt
        );
        return wrapper;
    }

    private void applySort(LambdaQueryWrapper<JobEntity> wrapper, String sortBy, String sortOrder) {
        boolean asc = "asc".equalsIgnoreCase(sortOrder);
        if ("salary".equalsIgnoreCase(sortBy)) {
            if (asc) {
                wrapper.orderByAsc(JobEntity::getSalaryMax).orderByAsc(JobEntity::getUpdatedAt);
            } else {
                wrapper.orderByDesc(JobEntity::getSalaryMax).orderByDesc(JobEntity::getUpdatedAt);
            }
            return;
        }

        if (asc) {
            wrapper.orderByAsc(JobEntity::getUpdatedAt);
        } else {
            wrapper.orderByDesc(JobEntity::getUpdatedAt);
        }
    }

    private Map<Long, String> loadCompanyNameMap(List<JobEntity> jobs) {
        if (jobs == null || jobs.isEmpty()) {
            return Collections.emptyMap();
        }
        List<Long> companyIds = jobs.stream()
            .map(JobEntity::getCompanyId)
            .filter(Objects::nonNull)
            .distinct()
            .toList();
        if (companyIds.isEmpty()) {
            return Collections.emptyMap();
        }

        return companyMapper.selectBatchIds(companyIds)
            .stream()
            .collect(Collectors.toMap(CompanyEntity::getId, CompanyEntity::getCompanyName, (left, right) -> left));
    }

    private List<String> parseSkillTags(String skillTagsText) {
        if (!StringUtils.hasText(skillTagsText)) {
            return List.of();
        }
        Set<String> skills = Arrays.stream(skillTagsText.split("[,，、\\s]+"))
            .map(String::trim)
            .filter(StringUtils::hasText)
            .collect(Collectors.toCollection(LinkedHashSet::new));
        return List.copyOf(skills);
    }

    private String formatSalaryRange(Integer salaryMin, Integer salaryMax, Integer isSalaryNegotiable) {
        if (Objects.equals(isSalaryNegotiable, 1) && salaryMin == null && salaryMax == null) {
            return "Negotiable";
        }
        if (salaryMin != null && salaryMax != null) {
            return toKSalary(salaryMin) + "-" + toKSalary(salaryMax);
        }
        if (salaryMin != null) {
            return toKSalary(salaryMin) + "+";
        }
        if (salaryMax != null) {
            return "0-" + toKSalary(salaryMax);
        }
        return "Negotiable";
    }

    private String toKSalary(Integer salary) {
        return (salary / 1000) + "K";
    }
}
