package com.vibecoding.jobcompass.modules.user.service.impl;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.vibecoding.jobcompass.common.exception.BusinessException;
import com.vibecoding.jobcompass.modules.user.entity.UserEntity;
import com.vibecoding.jobcompass.modules.user.mapper.UserMapper;
import com.vibecoding.jobcompass.modules.user.service.UserService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;
import java.util.Objects;

@Service
public class UserServiceImpl implements UserService {

    private static final Logger log = LoggerFactory.getLogger(UserServiceImpl.class);

    private final UserMapper userMapper;
    private final PasswordEncoder passwordEncoder;

    public UserServiceImpl(UserMapper userMapper, PasswordEncoder passwordEncoder) {
        this.userMapper = userMapper;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    @Transactional
    public Long register(String phone, String rawPassword, String nickname) {
        if (findByPhone(phone) != null) {
            throw new BusinessException("A0409", "该手机号已注册");
        }

        UserEntity userEntity = new UserEntity();
        userEntity.setPhone(phone);
        userEntity.setPasswordHash(passwordEncoder.encode(rawPassword));
        userEntity.setNickname(nickname);
        userEntity.setCareerStage(0);
        userEntity.setStatus(1);
        userEntity.setRole("ROLE_USER");

        try {
            userMapper.insert(userEntity);
        } catch (DuplicateKeyException ex) {
            throw new BusinessException("A0409", "该手机号已注册");
        }

        log.info("操作:{} 用户:{} 结果:{}", "REGISTER", userEntity.getId(), "SUCCESS");
        return userEntity.getId();
    }

    @Override
    public UserEntity authenticate(String phone, String rawPassword) {
        UserEntity userEntity = findByPhone(phone);
        if (userEntity == null || !passwordEncoder.matches(rawPassword, userEntity.getPasswordHash())) {
            throw new BusinessException("A0401", "手机号或密码错误");
        }
        if (!Objects.equals(userEntity.getStatus(), 1)) {
            throw new BusinessException("A0403", "账号已被禁用");
        }
        return userEntity;
    }

    @Override
    public UserEntity getByIdOrThrow(Long userId) {
        UserEntity userEntity = userMapper.selectById(userId);
        if (userEntity == null) {
            throw new BusinessException("A0404", "用户不存在");
        }
        return userEntity;
    }

    @Override
    public UserEntity findByPhone(String phone) {
        if (!StringUtils.hasText(phone)) {
            return null;
        }
        return userMapper.selectOne(
            Wrappers.<UserEntity>lambdaQuery()
                .eq(UserEntity::getPhone, phone)
                .last("LIMIT 1")
        );
    }

    @Override
    @Transactional
    public void updateLastLoginTime(Long userId, LocalDateTime lastLoginAt) {
        UserEntity updateEntity = new UserEntity();
        updateEntity.setId(userId);
        updateEntity.setLastLoginAt(lastLoginAt);
        userMapper.updateById(updateEntity);
    }

    @Override
    @Transactional
    public UserEntity updateProfile(Long userId, UpdateProfileCommand command) {
        UserEntity userEntity = getByIdOrThrow(userId);

        if (command.nickname() != null) {
            userEntity.setNickname(command.nickname());
        }
        if (command.avatarUrl() != null) {
            userEntity.setAvatarUrl(command.avatarUrl());
        }
        if (command.careerStage() != null) {
            if (command.careerStage() < 0 || command.careerStage() > 2) {
                throw new BusinessException("B1001", "careerStage 取值范围为 0-2");
            }
            userEntity.setCareerStage(command.careerStage());
        }
        if (command.currentCity() != null) {
            userEntity.setCurrentCity(command.currentCity());
        }

        userMapper.updateById(userEntity);
        log.info("操作:{} 用户:{} 结果:{}", "UPDATE_PROFILE", userId, "SUCCESS");
        return getByIdOrThrow(userId);
    }
}
