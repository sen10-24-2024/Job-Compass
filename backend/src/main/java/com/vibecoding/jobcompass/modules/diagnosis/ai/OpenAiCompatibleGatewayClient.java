package com.vibecoding.jobcompass.modules.diagnosis.ai;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.vibecoding.jobcompass.common.exception.AiServiceException;
import com.vibecoding.jobcompass.common.exception.AiTimeoutException;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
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

/**
 * 标准 OpenAI Chat Completions 兼容网关客户端。
 * 支持 DeepSeek、通义千问、Moonshot、OpenAI 等兼容接口。
 * 激活条件：ai.mode=openai
 */
@Service
@ConditionalOnProperty(prefix = "ai", name = "mode", havingValue = "openai")
public class OpenAiCompatibleGatewayClient implements AiGatewayClient {

    private static final String PROFILE_SYSTEM_PROMPT = """
            你是一位资深职业顾问和简历诊断专家，擅长分析招聘需求与候选人简历的匹配度。
            请严格按照要求的 JSON 格式输出，不要输出任何 JSON 以外的内容，不要使用 markdown 代码块。
            """;

    private static final String PROFILE_USER_TEMPLATE = """
            请分析以下招聘 JD 和候选人简历，提取关键信息。

            【招聘 JD】
            %s

            【候选人简历】
            %s

            【岗位类型】%s

            请输出如下 JSON 格式（所有文字使用中文）：
            {
              "coreSkills": ["技能1", "技能2", ...],
              "hardRequirements": ["硬性要求1", "硬性要求2", ...],
              "softPreferences": ["软性偏好1", "软性偏好2", ...],
              "dynamicWeights": {
                "skill": 0.45,
                "experience": 0.25,
                "education": 0.15,
                "project": 0.15
              }
            }

            说明：
            - coreSkills：从 JD 中提取的核心技能要求，3-8 项
            - hardRequirements：JD 中明确要求必须具备的条件，2-5 项
            - softPreferences：JD 中的加分项或优先考虑条件，2-4 项
            - dynamicWeights：根据岗位类型调整各维度权重，四项之和必须等于 1.0
            """;

    private static final String REPORT_SYSTEM_PROMPT = """
            你是一位资深职业顾问和简历诊断专家，擅长对候选人简历进行深度分析并给出专业、具体、可操作的改进建议。
            请严格按照要求的 JSON 格式输出，不要输出任何 JSON 以外的内容，不要使用 markdown 代码块。
            所有文字内容必须使用中文，评分为 0-100 的数字。
            """;

    private static final String REPORT_USER_TEMPLATE = """
            请对以下候选人简历与招聘 JD 进行全面匹配诊断，生成详细的诊断报告。

            【招聘 JD】
            %s

            【候选人简历】
            %s

            【已提取的核心技能】%s
            【硬性要求】%s

            请输出如下 JSON 格式（所有文字使用中文，评分为 0-100 的整数或一位小数）：
            {
              "overallScore": 75,
              "skillScore": 80,
              "experienceScore": 70,
              "educationScore": 85,
              "projectScore": 65,
              "matchLevel": "MEDIUM",
              "summaryText": "综合评价摘要，2-3句话，指出主要优势和不足",
              "evidenceChain": [
                {
                  "evidenceKey": "EV1",
                  "jdRequirement": "JD 中的具体要求",
                  "resumeEvidence": "简历中对应的证据或描述",
                  "gapDescription": "差距说明或已满足说明"
                }
              ],
              "gapItems": [
                {
                  "gapKey": "GAP-1",
                  "gapTitle": "技能或经验缺口名称",
                  "priorityLevel": 1,
                  "description": "具体缺口描述和影响"
                }
              ],
              "recommendations": [
                {
                  "title": "建议标题",
                  "detail": "具体可操作的改进建议",
                  "priorityLevel": 1
                }
              ],
              "actionPlans": [
                {
                  "dayNo": 1,
                  "priorityLevel": 1,
                  "taskTitle": "第1天行动任务标题",
                  "taskDetail": "具体行动内容和方法",
                  "estimatedMinutes": 120,
                  "evidenceRef": "DAY-1",
                  "acceptanceCriteria": "完成标准",
                  "sortOrder": 1
                }
              ]
            }

            评分标准：
            - overallScore：综合匹配分，加权计算
            - skillScore：技能匹配度（核心技能覆盖率）
            - experienceScore：工作经验匹配度（年限、行业、职能）
            - educationScore：学历匹配度
            - projectScore：项目经历质量和相关性
            - matchLevel：HIGH（>=80）、MEDIUM（60-79）、LOW（<60）
            - evidenceChain：针对每个核心技能逐一分析，3-6 条
            - gapItems：简历中明显不足的地方，1-4 条，priorityLevel 1=高 2=中 3=低
            - recommendations：具体改进建议，2-4 条
            - actionPlans：7天行动计划，必须恰好 7 条（dayNo 1-7），每天一个具体任务
            """;

    private final AiGatewayProperties props;
    private final ObjectMapper objectMapper;
    private final RestClient restClient;

    public OpenAiCompatibleGatewayClient(AiGatewayProperties props, ObjectMapper objectMapper) {
        this.props = props;
        this.objectMapper = objectMapper;

        SimpleClientHttpRequestFactory factory = new SimpleClientHttpRequestFactory();
        factory.setConnectTimeout(props.getConnectTimeoutMs());
        factory.setReadTimeout(props.getReadTimeoutMs());
        this.restClient = RestClient.builder().requestFactory(factory).build();
    }

    @Override
    public String provider() {
        return "OPENAI_COMPATIBLE";
    }

    @Override
    public String model() {
        return props.getModel();
    }

    @Override
    public ProfileResult analyzeProfile(String jdText, String resumeText, String detectedJobType) {
        String userPrompt = String.format(PROFILE_USER_TEMPLATE,
            safe(jdText), safe(resumeText), safe(detectedJobType));

        String jsonText = callChatCompletions(PROFILE_SYSTEM_PROMPT, userPrompt);
        Map<String, Object> data = parseJson(jsonText);

        List<String> coreSkills = toStringList(data.get("coreSkills"));
        List<String> hardRequirements = toStringList(data.get("hardRequirements"));
        List<String> softPreferences = toStringList(data.get("softPreferences"));
        Map<String, Double> dynamicWeights = toDoubleMap(data.get("dynamicWeights"));
        if (dynamicWeights.isEmpty()) {
            dynamicWeights = defaultWeights();
        }

        return new ProfileResult(coreSkills, hardRequirements, softPreferences, dynamicWeights, data);
    }

    @Override
    public ReportResult analyzeReport(String jdText, String resumeText, ProfileResult profileResult) {
        String userPrompt = String.format(REPORT_USER_TEMPLATE,
            safe(jdText),
            safe(resumeText),
            String.join("、", profileResult.coreSkills()),
            String.join("、", profileResult.hardRequirements()));

        String jsonText = callChatCompletions(REPORT_SYSTEM_PROMPT, userPrompt);
        Map<String, Object> data = parseJson(jsonText);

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
        List<ActionPlanDraft> actionPlans = toActionPlanDrafts(data.get("actionPlans"));

        return new ReportResult(
            overallScore, skillScore, experienceScore, educationScore, projectScore,
            matchLevel, summaryText, evidenceChain, gapItems, recommendations, data, actionPlans
        );
    }

    private String callChatCompletions(String systemPrompt, String userPrompt) {
        if (!StringUtils.hasText(props.getBaseUrl())) {
            throw new AiServiceException("C2001", "AI base-url 未配置");
        }
        if (!StringUtils.hasText(props.getApiKey()) || props.getApiKey().startsWith("replace_")) {
            throw new AiServiceException("C2001", "AI api-key 未配置或仍为占位符");
        }

        // 构造标准 OpenAI Chat Completions 请求体
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("model", props.getModel());
        body.put("temperature", 0.3);
        body.put("max_tokens", 4096);

        List<Map<String, String>> messages = new ArrayList<>();
        messages.add(Map.of("role", "system", "content", systemPrompt));
        messages.add(Map.of("role", "user", "content", userPrompt));
        body.put("messages", messages);

        // 拼接 /chat/completions 端点
        String endpoint = props.getBaseUrl().replaceAll("/+$", "") + "/chat/completions";

        try {
            Map<String, Object> response = restClient.post()
                .uri(endpoint)
                .header(HttpHeaders.AUTHORIZATION, "Bearer " + props.getApiKey())
                .contentType(MediaType.APPLICATION_JSON)
                .body(body)
                .retrieve()
                .body(new org.springframework.core.ParameterizedTypeReference<Map<String, Object>>() {});

            if (response == null) {
                throw new AiServiceException("C2001", "AI 返回空响应");
            }

            // 解析 choices[0].message.content
            Object choices = response.get("choices");
            if (!(choices instanceof List<?> choiceList) || choiceList.isEmpty()) {
                throw new AiServiceException("C2001", "AI 响应中 choices 为空");
            }
            Object first = choiceList.get(0);
            if (!(first instanceof Map<?, ?> choiceMap)) {
                throw new AiServiceException("C2001", "AI 响应格式异常");
            }
            Object message = choiceMap.get("message");
            if (!(message instanceof Map<?, ?> msgMap)) {
                throw new AiServiceException("C2001", "AI 响应 message 字段缺失");
            }
            Object content = msgMap.get("content");
            if (content == null || String.valueOf(content).isBlank()) {
                throw new AiServiceException("C2001", "AI 返回内容为空");
            }
            return String.valueOf(content).trim();

        } catch (RestClientResponseException ex) {
            throw new AiServiceException("C2001", "AI 服务调用失败: HTTP " + ex.getRawStatusCode(), ex.getRawStatusCode(), ex);
        } catch (ResourceAccessException ex) {
            if (ex.getCause() instanceof SocketTimeoutException) {
                throw new AiTimeoutException("AI 服务超时", ex);
            }
            throw new AiServiceException("C2001", "AI 网络访问失败", null, ex);
        } catch (AiTimeoutException ex) {
            throw ex;
        } catch (AiServiceException ex) {
            throw ex;
        } catch (Exception ex) {
            throw new AiServiceException("C2001", "AI 响应解析失败", null, ex);
        }
    }

    private Map<String, Object> parseJson(String text) {
        // 去除可能的 markdown 代码块包裹
        String cleaned = text.trim();
        if (cleaned.startsWith("```")) {
            int firstNewline = cleaned.indexOf('\n');
            if (firstNewline >= 0) {
                cleaned = cleaned.substring(firstNewline + 1);
            }
            if (cleaned.endsWith("```")) {
                cleaned = cleaned.substring(0, cleaned.lastIndexOf("```")).trim();
            }
        }
        try {
            return objectMapper.readValue(cleaned, new TypeReference<Map<String, Object>>() {});
        } catch (Exception ex) {
            throw new AiServiceException("C2001", "AI 返回内容不是合法 JSON: " + cleaned.substring(0, Math.min(200, cleaned.length())), null, ex);
        }
    }

    private String safe(String s) {
        return s == null ? "" : s;
    }

    private List<String> toStringList(Object value) {
        if (!(value instanceof List<?> list)) return List.of();
        List<String> results = new ArrayList<>();
        for (Object item : list) {
            if (item == null) continue;
            String text = String.valueOf(item).trim();
            if (!text.isEmpty()) results.add(text);
        }
        return results;
    }

    private Map<String, Double> toDoubleMap(Object value) {
        Map<String, Double> results = new LinkedHashMap<>();
        if (!(value instanceof Map<?, ?> map)) return results;
        for (Map.Entry<?, ?> entry : map.entrySet()) {
            if (entry.getKey() == null || entry.getValue() == null) continue;
            try {
                results.put(String.valueOf(entry.getKey()), Double.parseDouble(String.valueOf(entry.getValue())));
            } catch (NumberFormatException ignored) {}
        }
        return results;
    }

    private List<Map<String, Object>> toMapList(Object value) {
        if (!(value instanceof List<?> list)) return List.of();
        List<Map<String, Object>> results = new ArrayList<>();
        for (Object item : list) {
            if (!(item instanceof Map<?, ?> map)) continue;
            results.add(objectMapper.convertValue(map, new TypeReference<Map<String, Object>>() {}));
        }
        return results;
    }

    private List<ActionPlanDraft> toActionPlanDrafts(Object value) {
        if (!(value instanceof List<?> list)) return List.of();
        List<ActionPlanDraft> drafts = new ArrayList<>();
        for (Object item : list) {
            if (!(item instanceof Map<?, ?> map)) continue;
            Map<String, Object> row = objectMapper.convertValue(map, new TypeReference<Map<String, Object>>() {});
            drafts.add(new ActionPlanDraft(
                toInt(row.get("dayNo"), 1),
                toInt(row.get("priorityLevel"), 2),
                toText(row.get("taskTitle")),
                toText(row.get("taskDetail")),
                toInt(row.get("estimatedMinutes"), 90),
                toText(row.get("evidenceRef")),
                toText(row.get("acceptanceCriteria")),
                toInt(row.get("sortOrder"), 1)
            ));
        }
        return drafts;
    }

    private String toText(Object value) {
        return value == null ? "" : String.valueOf(value);
    }

    private BigDecimal toBigDecimal(Object value) {
        if (value == null) return BigDecimal.ZERO;
        try {
            return new BigDecimal(String.valueOf(value));
        } catch (NumberFormatException ex) {
            return BigDecimal.ZERO;
        }
    }

    private int toInt(Object value, int defaultValue) {
        if (value == null) return defaultValue;
        try {
            return Integer.parseInt(String.valueOf(value));
        } catch (NumberFormatException ex) {
            return defaultValue;
        }
    }

    private Map<String, Object> toMap(Object value) {
        if (!(value instanceof Map<?, ?> map)) return Map.of();
        return objectMapper.convertValue(map, new TypeReference<Map<String, Object>>() {});
    }

    private Map<String, Double> defaultWeights() {
        Map<String, Double> w = new LinkedHashMap<>();
        w.put("skill", 0.45);
        w.put("experience", 0.25);
        w.put("education", 0.15);
        w.put("project", 0.15);
        return w;
    }
}
