package com.vibecoding.jobcompass.modules.diagnosis.ai;

import com.vibecoding.jobcompass.common.exception.AiServiceException;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Component
public class DiagnosisRuleEngine {

    private static final Pattern YEAR_PATTERN = Pattern.compile("(\\d+)\\s*(?:年|years?)", Pattern.CASE_INSENSITIVE);

    private static final List<String> SKILL_DICTIONARY = List.of(
        // 后端/通用技术
        "Java", "Spring", "Spring Boot", "MySQL", "Redis", "Kafka", "Docker", "Kubernetes",
        "Python", "Golang", "Vue", "React", "JavaScript", "TypeScript", "Linux",
        "Microservice", "Database", "Message Queue",
        // 设计类
        "Figma", "Sketch", "Photoshop", "Illustrator", "InDesign", "After Effects",
        "UI设计", "UX设计", "交互设计", "视觉设计", "原型设计", "用户体验",
        "UI", "UX", "设计规范", "设计系统", "品牌设计", "平面设计",
        // 产品类
        "Axure", "墨刀", "产品设计", "需求分析", "用户调研", "竞品分析",
        "产品规划", "产品迭代", "PRD", "原型", "用户故事", "产品经理",
        // 运营类
        "用户运营", "内容运营", "活动运营", "数据运营", "社群运营",
        "增长运营", "SEO", "SEM", "新媒体", "微信公众号", "抖音", "小红书",
        "用户增长", "留存", "转化率", "DAU", "MAU",
        // 数据类
        "数据分析", "数据挖掘", "机器学习", "深度学习", "SQL", "Excel",
        "Tableau", "Power BI", "Spark", "Hadoop", "数据仓库", "ETL",
        "A/B测试", "统计分析", "R语言", "数据可视化"
    );

    public AiGatewayClient.ProfileResult buildProfileResult(String jdText, String resumeText, String detectedJobType) {
        List<String> dictionarySkills = extractSkillsByDictionary(jdText);
        if (dictionarySkills.isEmpty() && "GENERAL".equals(detectedJobType)) {
            throw new AiServiceException("C2003",
                "岗位类型识别不足（GENERAL），且未从 JD 中提取到任何已知技能。请补充更详细的岗位描述或职位要求后重新发起诊断。");
        }
        List<String> coreSkills = extractCoreSkillsFromDictionary(dictionarySkills, detectedJobType);
        List<String> hardRequirements = extractSentencesByKeyword(jdText, List.of("must", "required", "need", "熟悉", "掌握"));
        List<String> softPreferences = extractSentencesByKeyword(jdText, List.of("preferred", "plus", "沟通", "团队", "协作"));
        Map<String, Double> dynamicWeights = defaultDynamicWeights();

        Map<String, Object> rawResponse = new LinkedHashMap<>();
        rawResponse.put("detectedJobType", detectedJobType);
        rawResponse.put("coreSkillCount", coreSkills.size());
        rawResponse.put("resumeLength", resumeText == null ? 0 : resumeText.length());
        rawResponse.put("engine", "RULE_ENGINE_V1");

        return new AiGatewayClient.ProfileResult(coreSkills, hardRequirements, softPreferences, dynamicWeights, rawResponse);
    }

    public AiGatewayClient.ReportResult buildReportResult(
        String jdText,
        String resumeText,
        AiGatewayClient.ProfileResult profileResult
    ) {
        String jd = jdText == null ? "" : jdText;
        String resume = resumeText == null ? "" : resumeText;
        List<String> coreSkills = profileResult.coreSkills();

        int matchedSkillCount = countMatchedSkills(coreSkills, resume);
        BigDecimal skillScore = calculateSkillScore(coreSkills.size(), matchedSkillCount);
        BigDecimal experienceScore = calculateExperienceScore(jd, resume);
        BigDecimal educationScore = calculateEducationScore(jd, resume);
        BigDecimal projectScore = calculateProjectScore(resume);

        BigDecimal overallScore = calculateOverallScore(
            skillScore,
            experienceScore,
            educationScore,
            projectScore,
            profileResult.dynamicWeights()
        );
        String matchLevel = decideMatchLevel(overallScore);
        List<Map<String, Object>> evidenceChain = buildEvidenceChain(coreSkills, resume);
        List<Map<String, Object>> gapItems = buildGapItems(coreSkills, resume);
        List<Map<String, Object>> recommendations = buildRecommendations(gapItems);
        List<AiGatewayClient.ActionPlanDraft> actionPlans = buildActionPlans(recommendations);

        String summaryText = "Overall match score: " + overallScore
            + ", level: " + matchLevel
            + ", matched core skills: " + matchedSkillCount + "/" + coreSkills.size();

        Map<String, Object> rawResponse = new LinkedHashMap<>();
        rawResponse.put("matchedSkillCount", matchedSkillCount);
        rawResponse.put("coreSkillCount", coreSkills.size());
        rawResponse.put("matchLevel", matchLevel);
        rawResponse.put("engine", "RULE_ENGINE_V1");

        return new AiGatewayClient.ReportResult(
            overallScore,
            skillScore,
            experienceScore,
            educationScore,
            projectScore,
            matchLevel,
            summaryText,
            evidenceChain,
            gapItems,
            recommendations,
            rawResponse,
            actionPlans
        );
    }

    private List<String> extractCoreSkillsFromDictionary(List<String> dictionarySkills, String detectedJobType) {
        Set<String> skills = new LinkedHashSet<>(dictionarySkills);
        if (skills.isEmpty() && StringUtils.hasText(detectedJobType)) {
            skills.add(detectedJobType);
        }
        if (skills.isEmpty()) {
            skills.addAll(List.of("Problem Solving", "Communication", "Engineering"));
        }
        return skills.stream().limit(8).toList();
    }

    private List<String> extractCoreSkills(String jdText, String detectedJobType) {
        Set<String> skills = new LinkedHashSet<>(extractSkillsByDictionary(jdText));
        if (skills.isEmpty() && StringUtils.hasText(detectedJobType)) {
            skills.add(detectedJobType);
        }
        if (skills.isEmpty()) {
            skills.addAll(List.of("Problem Solving", "Communication", "Engineering"));
        }
        return skills.stream().limit(8).toList();
    }

    private List<String> extractSkillsByDictionary(String text) {
        if (!StringUtils.hasText(text)) {
            return List.of();
        }
        String content = text.toLowerCase(Locale.ROOT);
        return SKILL_DICTIONARY.stream()
            .filter(skill -> content.contains(skill.toLowerCase(Locale.ROOT)))
            .sorted(Comparator.naturalOrder())
            .toList();
    }

    private List<String> extractSentencesByKeyword(String text, List<String> keywords) {
        if (!StringUtils.hasText(text)) {
            return List.of();
        }
        String[] sentences = text.split("[。；;\\n]");
        List<String> results = new ArrayList<>();
        for (String sentence : sentences) {
            String trimmed = sentence == null ? "" : sentence.trim();
            if (!StringUtils.hasText(trimmed)) {
                continue;
            }
            boolean hit = keywords.stream().anyMatch(k -> trimmed.toLowerCase(Locale.ROOT).contains(k.toLowerCase(Locale.ROOT)));
            if (hit) {
                results.add(trimmed);
            }
            if (results.size() >= 8) {
                break;
            }
        }
        return results;
    }

    private int countMatchedSkills(List<String> coreSkills, String resumeText) {
        if (coreSkills == null || coreSkills.isEmpty() || !StringUtils.hasText(resumeText)) {
            return 0;
        }
        int matched = 0;
        for (String skill : coreSkills) {
            if (containsIgnoreCase(resumeText, skill)) {
                matched++;
            }
        }
        return matched;
    }

    private BigDecimal calculateSkillScore(int coreSkillCount, int matchedSkillCount) {
        if (coreSkillCount <= 0) {
            return BigDecimal.valueOf(75);
        }
        double ratio = matchedSkillCount * 1.0D / coreSkillCount;
        return roundScore(40 + ratio * 60);
    }

    private BigDecimal calculateExperienceScore(String jdText, String resumeText) {
        int requiredYears = extractMaxYears(jdText);
        int resumeYears = extractMaxYears(resumeText);
        if (requiredYears <= 0) {
            return roundScore(70 + Math.min(resumeYears * 5, 20));
        }
        if (resumeYears >= requiredYears) {
            return roundScore(85 + Math.min((resumeYears - requiredYears) * 3, 10));
        }
        return roundScore(45 + (resumeYears * 40.0D) / requiredYears);
    }

    private BigDecimal calculateEducationScore(String jdText, String resumeText) {
        String jd = jdText == null ? "" : jdText;
        String resume = resumeText == null ? "" : resumeText;
        if (jd.contains("博士")) {
            return roundScore(resume.contains("博士") ? 92 : 55);
        }
        if (jd.contains("硕士")) {
            return roundScore(resume.contains("硕士") || resume.contains("博士") ? 88 : 60);
        }
        if (jd.contains("本科")) {
            return roundScore(resume.contains("本科") || resume.contains("硕士") || resume.contains("博士") ? 84 : 62);
        }
        return roundScore(75);
    }

    private BigDecimal calculateProjectScore(String resumeText) {
        if (!StringUtils.hasText(resumeText)) {
            return roundScore(50);
        }
        int hit = 0;
        for (String keyword : List.of("项目", "project", "负责", "设计", "优化", "上线")) {
            if (resumeText.toLowerCase(Locale.ROOT).contains(keyword.toLowerCase(Locale.ROOT))) {
                hit++;
            }
        }
        return roundScore(Math.min(95, 50 + hit * 8));
    }

    private BigDecimal calculateOverallScore(
        BigDecimal skillScore,
        BigDecimal experienceScore,
        BigDecimal educationScore,
        BigDecimal projectScore,
        Map<String, Double> weights
    ) {
        double total = skillScore.doubleValue() * weights.getOrDefault("skill", 0.45)
            + experienceScore.doubleValue() * weights.getOrDefault("experience", 0.25)
            + educationScore.doubleValue() * weights.getOrDefault("education", 0.15)
            + projectScore.doubleValue() * weights.getOrDefault("project", 0.15);
        return roundScore(total);
    }

    private String decideMatchLevel(BigDecimal overallScore) {
        if (overallScore.compareTo(BigDecimal.valueOf(80)) >= 0) {
            return "HIGH";
        }
        if (overallScore.compareTo(BigDecimal.valueOf(60)) >= 0) {
            return "MEDIUM";
        }
        return "LOW";
    }

    private List<Map<String, Object>> buildEvidenceChain(List<String> coreSkills, String resumeText) {
        List<Map<String, Object>> evidenceChain = new ArrayList<>();
        int index = 1;
        for (String skill : coreSkills.stream().limit(8).toList()) {
            boolean matched = containsIgnoreCase(resumeText, skill);
            Map<String, Object> item = new LinkedHashMap<>();
            item.put("evidenceKey", "EV" + index++);
            item.put("jdRequirement", "Master " + skill);
            item.put("resumeEvidence", matched ? "Resume mentions " + skill : "No direct evidence found for " + skill);
            item.put("gapDescription", matched ? "Requirement covered" : "Add project evidence for this skill");
            evidenceChain.add(item);
        }
        return evidenceChain;
    }

    private List<Map<String, Object>> buildGapItems(List<String> coreSkills, String resumeText) {
        List<Map<String, Object>> gaps = new ArrayList<>();
        int priority = 1;
        for (String skill : coreSkills) {
            if (containsIgnoreCase(resumeText, skill)) {
                continue;
            }
            Map<String, Object> item = new LinkedHashMap<>();
            item.put("gapKey", "GAP-" + priority);
            item.put("gapTitle", skill + " evidence is insufficient");
            item.put("priorityLevel", priority <= 2 ? 1 : 2);
            item.put("description", "Add measurable project outcomes and technical details for " + skill);
            gaps.add(item);
            priority++;
            if (priority > 5) {
                break;
            }
        }
        return gaps;
    }

    private List<Map<String, Object>> buildRecommendations(List<Map<String, Object>> gapItems) {
        if (gapItems == null || gapItems.isEmpty()) {
            Map<String, Object> fallback = new LinkedHashMap<>();
            fallback.put("title", "Improve resume structure");
            fallback.put("detail", "Add key achievements, measurable outcomes, and technical decision details");
            fallback.put("priorityLevel", 2);
            return List.of(fallback);
        }
        return gapItems.stream().map(gap -> {
            String title = String.valueOf(gap.getOrDefault("gapTitle", "Skill gap"));
            Integer priorityLevel = (Integer) gap.getOrDefault("priorityLevel", 2);
            Map<String, Object> recommendation = new LinkedHashMap<>();
            recommendation.put("title", "Strengthen: " + title);
            recommendation.put("detail", "Prepare concrete project evidence and measurable results");
            recommendation.put("priorityLevel", priorityLevel);
            return recommendation;
        }).toList();
    }

    private List<AiGatewayClient.ActionPlanDraft> buildActionPlans(List<Map<String, Object>> recommendations) {
        List<AiGatewayClient.ActionPlanDraft> plans = new ArrayList<>();
        for (int day = 1; day <= 7; day++) {
            Map<String, Object> source = recommendations.get((day - 1) % recommendations.size());
            String title = String.valueOf(source.getOrDefault("title", "Resume optimization"));
            String detail = String.valueOf(source.getOrDefault("detail", "Complete and review the task"));
            int priorityLevel = day <= 2 ? 1 : (day <= 5 ? 2 : 3);
            plans.add(new AiGatewayClient.ActionPlanDraft(
                day,
                priorityLevel,
                "Day " + day + " - " + title,
                detail,
                priorityLevel == 1 ? 120 : 90,
                "DAY-" + day,
                "Output can be reviewed and reflected in resume",
                day
            ));
        }
        return plans;
    }

    private int extractMaxYears(String text) {
        if (!StringUtils.hasText(text)) {
            return 0;
        }
        Matcher matcher = YEAR_PATTERN.matcher(text);
        int max = 0;
        while (matcher.find()) {
            int value = Integer.parseInt(matcher.group(1));
            if (value > max) {
                max = value;
            }
        }
        return max;
    }

    private boolean containsIgnoreCase(String text, String part) {
        if (!StringUtils.hasText(text) || !StringUtils.hasText(part)) {
            return false;
        }
        return text.toLowerCase(Locale.ROOT).contains(part.toLowerCase(Locale.ROOT));
    }

    private BigDecimal roundScore(double value) {
        double bounded = Math.max(0, Math.min(100, value));
        return BigDecimal.valueOf(bounded).setScale(2, RoundingMode.HALF_UP);
    }

    private Map<String, Double> defaultDynamicWeights() {
        Map<String, Double> weights = new LinkedHashMap<>();
        weights.put("skill", 0.45);
        weights.put("experience", 0.25);
        weights.put("education", 0.15);
        weights.put("project", 0.15);
        return weights;
    }
}