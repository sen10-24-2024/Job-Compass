package com.vibecoding.jobcompass.modules.insight.service.impl;

import com.vibecoding.jobcompass.common.exception.BusinessException;
import com.vibecoding.jobcompass.modules.insight.mapper.InsightMapper;
import com.vibecoding.jobcompass.modules.insight.service.InsightService;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class InsightServiceImpl implements InsightService {

    private static final int TOP_N_SKILLS = 10;
    private static final int SKILL_SAMPLE_LIMIT = 3000;
    private static final int TREND_WEEKS = 12;
    private static final int TREND_MONTHS = 6;
    private static final List<String> SALARY_BUCKET_ORDER = List.of(
        "0-10K",
        "10K-15K",
        "15K-20K",
        "20K-25K",
        "25K-30K",
        "30K+"
    );

    private final InsightMapper insightMapper;

    public InsightServiceImpl(InsightMapper insightMapper) {
        this.insightMapper = insightMapper;
    }

    @Override
    public SkillsHeatData skillsHeat(String city, String jobType, String experienceLevel, String timeRange) {
        String normalizedCity = normalize(city);
        String normalizedJobType = normalize(jobType);
        String normalizedExperienceLevel = normalize(experienceLevel);
        Integer recentDays = parseTimeRangeDays(timeRange);

        LocalDateTime updatedAt = insightMapper.selectLatestUpdatedAt(
            normalizedCity,
            normalizedJobType,
            normalizedExperienceLevel,
            recentDays
        );
        List<Map<String, Object>> skillTagRows = insightMapper.selectSkillTagTexts(
            normalizedCity,
            normalizedJobType,
            normalizedExperienceLevel,
            recentDays,
            SKILL_SAMPLE_LIMIT
        );

        Map<String, Long> skillCountMap = parseSkillCounts(skillTagRows);
        List<SkillHeatItem> items;
        if (skillCountMap.isEmpty()) {
            items = buildFallbackJobTypeHeat(normalizedCity, normalizedJobType, normalizedExperienceLevel, recentDays);
        } else {
            items = buildHeatItems(skillCountMap);
        }

        return new SkillsHeatData(updatedAt, normalizedCity, normalizedJobType, items);
    }

    @Override
    public SalaryDistributionData salaryDistribution(String city, String jobType, String experienceLevel, String timeRange) {
        String normalizedCity = normalize(city);
        String normalizedJobType = normalize(jobType);
        String normalizedExperienceLevel = normalize(experienceLevel);
        Integer recentDays = parseTimeRangeDays(timeRange);

        List<Map<String, Object>> rows = insightMapper.selectSalaryDistribution(
            normalizedCity,
            normalizedJobType,
            normalizedExperienceLevel,
            recentDays
        );
        Map<String, Long> countMap = new HashMap<>();
        for (Map<String, Object> row : rows) {
            String range = toText(row.get("rangeLabel"));
            if (!StringUtils.hasText(range)) {
                continue;
            }
            countMap.put(range, parseLong(row.get("totalCount")));
        }

        List<SalaryBucket> buckets = SALARY_BUCKET_ORDER.stream()
            .map(range -> new SalaryBucket(range, countMap.getOrDefault(range, 0L)))
            .toList();
        return new SalaryDistributionData(normalizedCity, normalizedJobType, buckets);
    }

    @Override
    public JobTrendData jobTrend(String city, String jobType, String experienceLevel, String timeRange, String granularity) {
        String normalizedCity = normalize(city);
        String normalizedJobType = normalize(jobType);
        String normalizedExperienceLevel = normalize(experienceLevel);
        String normalizedGranularity = normalizeGranularity(granularity);
        Integer recentDays = parseTimeRangeDays(timeRange);

        List<Map<String, Object>> rows = "month".equals(normalizedGranularity)
            ? insightMapper.selectJobTrendByMonth(
                normalizedCity,
                normalizedJobType,
                normalizedExperienceLevel,
                recentDays,
                TREND_MONTHS
            )
            : insightMapper.selectJobTrendByWeek(
                normalizedCity,
                normalizedJobType,
                normalizedExperienceLevel,
                recentDays,
                TREND_WEEKS
            );

        List<TrendPoint> points = rows.stream()
            .map(row -> new TrendPoint(toText(row.get("period")), parseLong(row.get("totalCount"))))
            .filter(point -> StringUtils.hasText(point.period()))
            .toList();

        return new JobTrendData(normalizedCity, normalizedJobType, normalizedGranularity, points);
    }

    private Map<String, Long> parseSkillCounts(List<Map<String, Object>> rows) {
        Map<String, Long> countMap = new HashMap<>();
        for (Map<String, Object> row : rows) {
            String raw = toText(row.get("skillTagsText"));
            if (!StringUtils.hasText(raw)) {
                continue;
            }
            String[] parts = raw.split("[,\\uFF0C\\u3001;\\uFF1B\\s]+");
            for (String part : parts) {
                String skill = part == null ? "" : part.trim();
                if (!StringUtils.hasText(skill)) {
                    continue;
                }
                countMap.merge(skill, 1L, Long::sum);
            }
        }
        return countMap;
    }

    private List<SkillHeatItem> buildFallbackJobTypeHeat(
        String city,
        String jobType,
        String experienceLevel,
        Integer recentDays
    ) {
        List<Map<String, Object>> rows = insightMapper.selectJobTypeHeat(city, jobType, experienceLevel, recentDays, TOP_N_SKILLS);
        Map<String, Long> countMap = new HashMap<>();
        for (Map<String, Object> row : rows) {
            String name = toText(row.get("skillName"));
            if (!StringUtils.hasText(name)) {
                continue;
            }
            countMap.put(name, parseLong(row.get("totalCount")));
        }
        return buildHeatItems(countMap);
    }

    private List<SkillHeatItem> buildHeatItems(Map<String, Long> countMap) {
        List<Map.Entry<String, Long>> sorted = countMap.entrySet().stream()
            .sorted(Map.Entry.<String, Long>comparingByValue(Comparator.reverseOrder())
                .thenComparing(Map.Entry::getKey))
            .limit(TOP_N_SKILLS)
            .toList();
        if (sorted.isEmpty()) {
            return List.of();
        }
        long max = sorted.get(0).getValue();
        return sorted.stream()
            .map(entry -> new SkillHeatItem(entry.getKey(), toHeatValue(entry.getValue(), max), entry.getValue()))
            .collect(Collectors.toList());
    }

    private double toHeatValue(long count, long maxCount) {
        if (maxCount <= 0) {
            return 0.0D;
        }
        double value = (count * 100.0D) / maxCount;
        return Math.round(value * 10.0D) / 10.0D;
    }

    private String normalizeGranularity(String granularity) {
        String normalized = normalize(granularity);
        if (!StringUtils.hasText(normalized)) {
            return "week";
        }
        String lower = normalized.toLowerCase(Locale.ROOT);
        if ("week".equals(lower) || "month".equals(lower)) {
            return lower;
        }
        throw new BusinessException("A0400", "granularity \u53ea\u652f\u6301 week \u6216 month");
    }

    private Integer parseTimeRangeDays(String timeRange) {
        String normalized = normalize(timeRange);
        if (!StringUtils.hasText(normalized)) {
            return null;
        }
        String lower = normalized.toLowerCase(Locale.ROOT);
        if ("all".equals(lower)) {
            return null;
        }
        if (!lower.endsWith("d")) {
            throw new BusinessException("A0400", "timeRange \u683c\u5f0f\u5fc5\u987b\u4e3a 7d/30d/90d/all");
        }
        String daysText = lower.substring(0, lower.length() - 1).trim();
        try {
            int days = Integer.parseInt(daysText);
            if (days <= 0 || days > 3650) {
                throw new BusinessException("A0400", "timeRange \u5929\u6570\u53d6\u503c\u8d85\u51fa\u8303\u56f4");
            }
            return days;
        } catch (NumberFormatException ex) {
            throw new BusinessException("A0400", "timeRange \u683c\u5f0f\u5fc5\u987b\u4e3a 7d/30d/90d/all");
        }
    }

    private String normalize(String text) {
        if (!StringUtils.hasText(text)) {
            return null;
        }
        return text.trim();
    }

    private String toText(Object value) {
        return value == null ? null : String.valueOf(value);
    }

    private long parseLong(Object value) {
        if (value instanceof Number number) {
            return number.longValue();
        }
        if (value == null) {
            return 0L;
        }
        try {
            return Long.parseLong(String.valueOf(value));
        } catch (NumberFormatException ex) {
            return 0L;
        }
    }
}
