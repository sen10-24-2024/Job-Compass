package com.vibecoding.jobcompass.modules.favorite.service.impl;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.vibecoding.jobcompass.common.exception.BusinessException;
import com.vibecoding.jobcompass.common.paging.PageParamUtils;
import com.vibecoding.jobcompass.modules.audit.service.AuditLogService;
import com.vibecoding.jobcompass.modules.favorite.entity.FavoriteEntity;
import com.vibecoding.jobcompass.modules.favorite.mapper.FavoriteMapper;
import com.vibecoding.jobcompass.modules.favorite.service.FavoriteService;
import com.vibecoding.jobcompass.modules.job.entity.CompanyEntity;
import com.vibecoding.jobcompass.modules.job.entity.JobEntity;
import com.vibecoding.jobcompass.modules.job.mapper.CompanyMapper;
import com.vibecoding.jobcompass.modules.job.mapper.JobMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

@Service
public class FavoriteServiceImpl implements FavoriteService {

    private static final Logger log = LoggerFactory.getLogger(FavoriteServiceImpl.class);

    private final FavoriteMapper favoriteMapper;
    private final JobMapper jobMapper;
    private final CompanyMapper companyMapper;
    private final AuditLogService auditLogService;

    public FavoriteServiceImpl(
        FavoriteMapper favoriteMapper,
        JobMapper jobMapper,
        CompanyMapper companyMapper,
        AuditLogService auditLogService
    ) {
        this.favoriteMapper = favoriteMapper;
        this.jobMapper = jobMapper;
        this.companyMapper = companyMapper;
        this.auditLogService = auditLogService;
    }

    @Override
    @Transactional
    public FavoriteResult addFavorite(Long userId, Long jobId) {
        JobEntity jobEntity = jobMapper.selectById(jobId);
        if (jobEntity == null || !Objects.equals(jobEntity.getSourceStatus(), 1)) {
            throw new BusinessException("A0404", "职位不存在");
        }

        FavoriteEntity favoriteEntity = new FavoriteEntity();
        favoriteEntity.setUserId(userId);
        favoriteEntity.setJobId(jobId);
        favoriteMapper.insert(favoriteEntity);

        auditLogService.record("ADD_FAVORITE", "JOB", String.valueOf(jobId), "0", null);
        log.info("操作:{} 用户:{} 结果:{}", "ADD_FAVORITE", userId, "SUCCESS");
        return new FavoriteResult(jobId);
    }

    @Override
    @Transactional
    public void cancelFavorite(Long userId, Long jobId) {
        favoriteMapper.delete(
            Wrappers.<FavoriteEntity>lambdaQuery()
                .eq(FavoriteEntity::getUserId, userId)
                .eq(FavoriteEntity::getJobId, jobId)
        );
        auditLogService.record("CANCEL_FAVORITE", "JOB", String.valueOf(jobId), "0", null);
        log.info("操作:{} 用户:{} 结果:{}", "CANCEL_FAVORITE", userId, "SUCCESS");
    }

    @Override
    public FavoritePageData listFavorites(Long userId, Integer pageNo, Integer pageSize) {
        int current = PageParamUtils.normalizePageNo(pageNo);
        int size = PageParamUtils.normalizePageSize(pageSize);

        Page<FavoriteEntity> pageRequest = Page.of(current, size);
        Page<FavoriteEntity> pageResult = favoriteMapper.selectPage(
            pageRequest,
            Wrappers.<FavoriteEntity>lambdaQuery()
                .eq(FavoriteEntity::getUserId, userId)
                .orderByDesc(FavoriteEntity::getCreatedAt)
        );

        List<FavoriteEntity> favorites = pageResult.getRecords();
        Map<Long, JobEntity> jobMap = loadJobMap(favorites);
        Map<Long, String> companyNameMap = loadCompanyNameMap(jobMap.values().stream().toList());

        List<FavoriteListItem> list = favorites.stream()
            .map(favorite -> {
                JobEntity job = jobMap.get(favorite.getJobId());
                if (job == null) {
                    return new FavoriteListItem(
                        favorite.getJobId(),
                        "职位已下线",
                        "",
                        "",
                        "面议",
                        "",
                        "",
                        null,
                        favorite.getCreatedAt()
                    );
                }
                return new FavoriteListItem(
                    job.getId(),
                    job.getTitle(),
                    companyNameMap.getOrDefault(job.getCompanyId(), ""),
                    job.getCity(),
                    formatSalaryRange(job.getSalaryMin(), job.getSalaryMax(), job.getIsSalaryNegotiable()),
                    job.getExperienceLevel(),
                    job.getSourcePlatform(),
                    job.getUpdatedAt(),
                    favorite.getCreatedAt()
                );
            })
            .toList();

        return new FavoritePageData(list, pageResult.getCurrent(), pageResult.getSize(), pageResult.getTotal());
    }

    private Map<Long, JobEntity> loadJobMap(List<FavoriteEntity> favorites) {
        if (favorites == null || favorites.isEmpty()) {
            return Collections.emptyMap();
        }
        List<Long> jobIds = favorites.stream()
            .map(FavoriteEntity::getJobId)
            .filter(Objects::nonNull)
            .distinct()
            .toList();
        if (jobIds.isEmpty()) {
            return Collections.emptyMap();
        }
        return jobMapper.selectBatchIds(jobIds)
            .stream()
            .collect(Collectors.toMap(JobEntity::getId, job -> job, (left, right) -> left));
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

    private String formatSalaryRange(Integer salaryMin, Integer salaryMax, Integer isSalaryNegotiable) {
        if (Objects.equals(isSalaryNegotiable, 1) && salaryMin == null && salaryMax == null) {
            return "面议";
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
        return "面议";
    }

    private String toKSalary(Integer salary) {
        return (salary / 1000) + "K";
    }
}
