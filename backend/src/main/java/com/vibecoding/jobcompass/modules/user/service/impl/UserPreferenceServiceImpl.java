package com.vibecoding.jobcompass.modules.user.service.impl;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.vibecoding.jobcompass.common.exception.BusinessException;
import com.vibecoding.jobcompass.modules.user.entity.UserPreferenceEntity;
import com.vibecoding.jobcompass.modules.user.mapper.UserPreferenceMapper;
import com.vibecoding.jobcompass.modules.user.service.UserPreferenceService;
import com.vibecoding.jobcompass.modules.user.service.UserService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.List;

@Service
public class UserPreferenceServiceImpl implements UserPreferenceService {

    private static final Logger log = LoggerFactory.getLogger(UserPreferenceServiceImpl.class);

    private static final TypeReference<List<String>> STRING_LIST_TYPE = new TypeReference<>() {
    };

    private final UserPreferenceMapper userPreferenceMapper;
    private final UserService userService;
    private final ObjectMapper objectMapper;

    public UserPreferenceServiceImpl(
        UserPreferenceMapper userPreferenceMapper,
        UserService userService,
        ObjectMapper objectMapper
    ) {
        this.userPreferenceMapper = userPreferenceMapper;
        this.userService = userService;
        this.objectMapper = objectMapper;
    }

    @Override
    public UserPreferenceData getByUserId(Long userId) {
        userService.getByIdOrThrow(userId);
        UserPreferenceEntity entity = findByUserId(userId);
        if (entity == null) {
            return new UserPreferenceData(List.of(), List.of(), null, null, List.of());
        }
        return toData(entity);
    }

    @Override
    @Transactional
    public UserPreferenceData saveOrUpdate(Long userId, UpdatePreferenceCommand command) {
        userService.getByIdOrThrow(userId);
        validateSalaryRange(command.expectedSalaryMin(), command.expectedSalaryMax());

        UserPreferenceEntity entity = findByUserId(userId);
        if (entity == null) {
            entity = new UserPreferenceEntity();
            entity.setUserId(userId);
            applyUpdate(entity, command);
            userPreferenceMapper.insert(entity);
        } else {
            applyUpdate(entity, command);
            userPreferenceMapper.updateById(entity);
        }

        log.info("操作:{} 用户:{} 结果:{}", "UPDATE_PREFERENCE", userId, "SUCCESS");
        return toData(entity);
    }

    private UserPreferenceEntity findByUserId(Long userId) {
        return userPreferenceMapper.selectOne(
            Wrappers.<UserPreferenceEntity>lambdaQuery()
                .eq(UserPreferenceEntity::getUserId, userId)
                .last("LIMIT 1")
        );
    }

    private void applyUpdate(UserPreferenceEntity entity, UpdatePreferenceCommand command) {
        entity.setPreferredCities(writeJson(command.preferredCities()));
        entity.setPreferredJobTypes(writeJson(command.preferredJobTypes()));
        entity.setExpectedSalaryMin(command.expectedSalaryMin());
        entity.setExpectedSalaryMax(command.expectedSalaryMax());
        entity.setPreferredSkills(writeJson(command.preferredSkills()));
    }

    private UserPreferenceData toData(UserPreferenceEntity entity) {
        return new UserPreferenceData(
            readJsonArray(entity.getPreferredCities()),
            readJsonArray(entity.getPreferredJobTypes()),
            entity.getExpectedSalaryMin(),
            entity.getExpectedSalaryMax(),
            readJsonArray(entity.getPreferredSkills())
        );
    }

    private void validateSalaryRange(Integer salaryMin, Integer salaryMax) {
        if (salaryMin != null && salaryMax != null && salaryMin > salaryMax) {
            throw new BusinessException("B1001", "expectedSalaryMin 不能大于 expectedSalaryMax");
        }
    }

    private String writeJson(List<String> value) {
        if (value == null) {
            return null;
        }
        try {
            return objectMapper.writeValueAsString(value);
        } catch (JsonProcessingException ex) {
            throw new IllegalStateException("JSON序列化失败", ex);
        }
    }

    private List<String> readJsonArray(String value) {
        if (!StringUtils.hasText(value)) {
            return List.of();
        }
        try {
            return objectMapper.readValue(value, STRING_LIST_TYPE);
        } catch (JsonProcessingException ex) {
            log.warn("用户偏好 JSON 反序列化失败，已降级为空数组: {}", ex.getMessage());
            return List.of();
        }
    }
}
