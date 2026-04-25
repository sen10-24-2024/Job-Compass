package com.vibecoding.jobcompass.modules.diagnosis.ai;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

public interface AiGatewayClient {

    String provider();

    String model();

    ProfileResult analyzeProfile(String jdText, String resumeText, String detectedJobType);

    ReportResult analyzeReport(String jdText, String resumeText, ProfileResult profileResult);

    record ProfileResult(
        List<String> coreSkills,
        List<String> hardRequirements,
        List<String> softPreferences,
        Map<String, Double> dynamicWeights,
        Map<String, Object> rawResponse
    ) {
    }

    record ReportResult(
        BigDecimal overallScore,
        BigDecimal skillScore,
        BigDecimal experienceScore,
        BigDecimal educationScore,
        BigDecimal projectScore,
        String matchLevel,
        String summaryText,
        List<Map<String, Object>> evidenceChain,
        List<Map<String, Object>> gapItems,
        List<Map<String, Object>> recommendations,
        Map<String, Object> rawResponse,
        List<ActionPlanDraft> actionPlans
    ) {
    }

    record ActionPlanDraft(
        Integer dayNo,
        Integer priorityLevel,
        String taskTitle,
        String taskDetail,
        Integer estimatedMinutes,
        String evidenceRef,
        String acceptanceCriteria,
        Integer sortOrder
    ) {
    }
}
