package com.vibecoding.jobcompass.modules.diagnosis.ai;

import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Service;

@Service
@ConditionalOnProperty(prefix = "ai", name = "mode", havingValue = "mock", matchIfMissing = true)
public class RuleEngineAiGatewayClient implements AiGatewayClient {

    private final DiagnosisRuleEngine diagnosisRuleEngine;

    public RuleEngineAiGatewayClient(DiagnosisRuleEngine diagnosisRuleEngine) {
        this.diagnosisRuleEngine = diagnosisRuleEngine;
    }

    @Override
    public String provider() {
        return "SIMULATED";
    }

    @Override
    public String model() {
        return "RULE_ENGINE_V1";
    }

    @Override
    public ProfileResult analyzeProfile(String jdText, String resumeText, String detectedJobType) {
        return diagnosisRuleEngine.buildProfileResult(jdText, resumeText, detectedJobType);
    }

    @Override
    public ReportResult analyzeReport(String jdText, String resumeText, ProfileResult profileResult) {
        return diagnosisRuleEngine.buildReportResult(jdText, resumeText, profileResult);
    }
}
