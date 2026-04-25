package com.vibecoding.jobcompass.config;

import jakarta.annotation.PostConstruct;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.env.Environment;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

import java.util.Arrays;

@Component
public class SecurityPropertyValidator {

    private static final Logger log = LoggerFactory.getLogger(SecurityPropertyValidator.class);

    private static final String DEFAULT_JWT_SECRET = "change_me_to_a_strong_secret_32_chars";
    private static final String DEFAULT_AI_API_KEY = "replace_with_real_key";

    @Value("${jwt.secret}")
    private String jwtSecret;

    @Value("${ai.api-key}")
    private String aiApiKey;

    @Value("${spring.datasource.password:}")
    private String dbPassword;

    private final Environment environment;

    public SecurityPropertyValidator(Environment environment) {
        this.environment = environment;
    }

    @PostConstruct
    public void validate() {
        boolean prodProfile = Arrays.stream(environment.getActiveProfiles())
            .anyMatch(profile -> "prod".equalsIgnoreCase(profile));

        if (prodProfile) {
            assertSafeForProduction();
            return;
        }

        if (DEFAULT_JWT_SECRET.equals(jwtSecret)) {
            log.warn("检测到默认 JWT_SECRET 占位值，仅允许在开发环境使用");
        }
        if (DEFAULT_AI_API_KEY.equals(aiApiKey)) {
            log.warn("检测到默认 AI_API_KEY 占位值，仅允许在开发环境使用");
        }
        if (!StringUtils.hasText(dbPassword)) {
            log.warn("检测到数据库空密码，仅允许在开发环境使用");
        }
    }

    private void assertSafeForProduction() {
        if (DEFAULT_JWT_SECRET.equals(jwtSecret)) {
            throw new IllegalStateException("生产环境禁止使用默认 JWT_SECRET");
        }
        if (!StringUtils.hasText(dbPassword)) {
            throw new IllegalStateException("生产环境数据库密码不能为空");
        }
        if (!StringUtils.hasText(aiApiKey) || DEFAULT_AI_API_KEY.equals(aiApiKey)) {
            throw new IllegalStateException("生产环境 AI_API_KEY 必须配置为安全值");
        }
    }
}
