package com.vibecoding.jobcompass.modules.diagnosis.ai;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.vibecoding.jobcompass.common.exception.AiServiceException;
import com.vibecoding.jobcompass.common.exception.AiTimeoutException;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientResponseException;

import java.math.BigDecimal;
import java.net.SocketTimeoutException;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
@ConditionalOnProperty(prefix = "ai", name = "mode", havingValue = "remote")
public class RemoteAiGatewayClient implements AiGatewayClient {

    private final AiGatewayProperties aiGatewayProperties;
    private final ObjectMapper objectMapper;
    private final RestClient restClient;

    public RemoteAiGatewayClient(AiGatewayProperties aiGatewayProperties, ObjectMapper objectMapper) {
        this.aiGatewayProperties = aiGatewayProperties;
        this.objectMapper = objectMapper;

        SimpleClientHttpRequestFactory requestFactory = new SimpleClientHttpRequestFactory();
        requestFactory.setConnectTimeout(aiGatewayProperties.getConnectTimeoutMs());
        requestFactory.setReadTimeout(aiGatewayProperties.getReadTimeoutMs());
        this.restClient = RestClient.builder().requestFactory(requestFactory).build();
    }

    @Override
    public String provider() {
        return "REMOTE";
    }

    @Override
    public String model() {
        return aiGatewayProperties.getModel();
    }

    @Override
    public ProfileResult analyzeProfile(String jdText, String resumeText, String detectedJobType) {
        Map<String, Object> payload = new LinkedHashMap<>();
        payload.put("operation", "profile_extract");
        payload.put("model", aiGatewayProperties.getModel());
        payload.put("jdText", jdText);
        payload.put("resumeText", resumeText);
        payload.put("detectedJobType", detectedJobType);

        Map<String, Object> data = callRemote(payload);
        List<String> coreSkills = toStringList(data.get("coreSkills"));
        List<String> hardRequirements = toStringList(data.get("hardRequirements"));
        List<String> softPreferences = toStringList(data.get("softPreferences"));
        Map<String, Double> dynamicWeights = toDoubleMap(data.get("dynamicWeights"));
        Map<String, Object> rawResponse = toMap(data.get("rawResponse"));
        if (rawResponse.isEmpty()) {
            rawResponse = data;
        }
        return new ProfileResult(coreSkills, hardRequirements, softPreferences, dynamicWeights, rawResponse);
    }

    @Override
    public ReportResult analyzeReport(String jdText, String resumeText, ProfileResult profileResult) {
        Map<String, Object> payload = new LinkedHashMap<>();
        payload.put("operation", "resume_report");
        payload.put("model", aiGatewayProperties.getModel());
        payload.put("jdText", jdText);
        payload.put("resumeText", resumeText);
        payload.put("profile", profileResult);

        Map<String, Object> data = callRemote(payload);
        BigDecimal overallScore = toBigDecimal(data.get("overallScore"));
        BigDecimal skillScore = toBigDecimal(data.get("skillScore"));
        BigDecimal experienceScore = toBigDecimal(data.get("experienceScore"));
        BigDecimal educationScore = toBigDecimal(data.get("educationScore"));
        BigDecimal projectScore = toBigDecimal(data.get("projectScore"));
        String matchLevel = toText(data.get("matchLevel"));
        String summaryText = toText(data.get("summaryText"));
        List<Map<String, Object>> evidenceChain = toMapList(data.get("evidenceChain"));
        List<Map<String, Object>> gapItems = toMapList(data.get("gapItems"));
        List<Map<String, Object>> recommendations = toMapList(data.get("recommendations"));
        Map<String, Object> rawResponse = toMap(data.get("rawResponse"));
        if (rawResponse.isEmpty()) {
            rawResponse = data;
        }
        List<ActionPlanDraft> actionPlans = toActionPlanDrafts(data.get("actionPlans"));

        return new ReportResult(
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

    private Map<String, Object> callRemote(Map<String, Object> payload) {
        if (!StringUtils.hasText(aiGatewayProperties.getBaseUrl())) {
            throw new AiServiceException("C2001", "AI base-url is missing");
        }
        try {
            Map<String, Object> response = restClient.post()
                .uri(aiGatewayProperties.getBaseUrl())
                .header(HttpHeaders.AUTHORIZATION, "Bearer " + aiGatewayProperties.getApiKey())
                .contentType(MediaType.APPLICATION_JSON)
                .body(payload)
                .retrieve()
                .body(new ParameterizedTypeReference<Map<String, Object>>() {
                });

            if (response == null || response.isEmpty()) {
                throw new AiServiceException("C2001", "AI returned empty response");
            }

            Object data = response.get("data");
            if (data instanceof Map<?, ?> dataMap) {
                return objectMapper.convertValue(dataMap, new TypeReference<Map<String, Object>>() {
                });
            }
            return response;
        } catch (RestClientResponseException ex) {
            throw new AiServiceException("C2001", "AI service call failed", ex.getRawStatusCode(), ex);
        } catch (ResourceAccessException ex) {
            if (ex.getCause() instanceof SocketTimeoutException) {
                throw new AiTimeoutException("AI service timeout", ex);
            }
            throw new AiServiceException("C2001", "AI network access failed", null, ex);
        } catch (AiServiceException ex) {
            throw ex;
        } catch (Exception ex) {
            throw new AiServiceException("C2001", "AI response parse failed", null, ex);
        }
    }

    private List<String> toStringList(Object value) {
        if (!(value instanceof List<?> list)) {
            return List.of();
        }
        List<String> results = new ArrayList<>();
        for (Object item : list) {
            if (item == null) {
                continue;
            }
            String text = String.valueOf(item).trim();
            if (!text.isEmpty()) {
                results.add(text);
            }
        }
        return results;
    }

    private Map<String, Double> toDoubleMap(Object value) {
        Map<String, Double> results = new LinkedHashMap<>();
        if (!(value instanceof Map<?, ?> map)) {
            return results;
        }
        for (Map.Entry<?, ?> entry : map.entrySet()) {
            if (entry.getKey() == null || entry.getValue() == null) {
                continue;
            }
            try {
                results.put(String.valueOf(entry.getKey()), Double.parseDouble(String.valueOf(entry.getValue())));
            } catch (NumberFormatException ignored) {
            }
        }
        return results;
    }

    private List<Map<String, Object>> toMapList(Object value) {
        if (!(value instanceof List<?> list)) {
            return List.of();
        }
        List<Map<String, Object>> results = new ArrayList<>();
        for (Object item : list) {
            if (!(item instanceof Map<?, ?> map)) {
                continue;
            }
            results.add(objectMapper.convertValue(map, new TypeReference<Map<String, Object>>() {
            }));
        }
        return results;
    }

    private List<ActionPlanDraft> toActionPlanDrafts(Object value) {
        if (!(value instanceof List<?> list)) {
            return List.of();
        }
        List<ActionPlanDraft> drafts = new ArrayList<>();
        for (Object item : list) {
            if (!(item instanceof Map<?, ?> map)) {
                continue;
            }
            Map<String, Object> row = objectMapper.convertValue(map, new TypeReference<Map<String, Object>>() {
            });
            drafts.add(new ActionPlanDraft(
                toInteger(row.get("dayNo"), 1),
                toInteger(row.get("priorityLevel"), 2),
                toText(row.get("taskTitle")),
                toText(row.get("taskDetail")),
                toInteger(row.get("estimatedMinutes"), 90),
                toText(row.get("evidenceRef")),
                toText(row.get("acceptanceCriteria")),
                toInteger(row.get("sortOrder"), 1)
            ));
        }
        return drafts;
    }

    private String toText(Object value) {
        return value == null ? "" : String.valueOf(value);
    }

    private BigDecimal toBigDecimal(Object value) {
        if (value == null) {
            return BigDecimal.ZERO;
        }
        try {
            return new BigDecimal(String.valueOf(value));
        } catch (NumberFormatException ex) {
            return BigDecimal.ZERO;
        }
    }

    private int toInteger(Object value, int defaultValue) {
        if (value == null) {
            return defaultValue;
        }
        try {
            return Integer.parseInt(String.valueOf(value));
        } catch (NumberFormatException ex) {
            return defaultValue;
        }
    }

    private Map<String, Object> toMap(Object value) {
        if (!(value instanceof Map<?, ?> map)) {
            return Map.of();
        }
        return objectMapper.convertValue(map, new TypeReference<Map<String, Object>>() {
        });
    }
}