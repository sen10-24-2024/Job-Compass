package com.vibecoding.jobcompass.modules.user.service;

import com.vibecoding.jobcompass.modules.user.entity.UserEntity;

import java.time.LocalDateTime;

public interface UserService {

    Long register(String phone, String rawPassword, String nickname);

    UserEntity authenticate(String phone, String rawPassword);

    UserEntity getByIdOrThrow(Long userId);

    UserEntity findByPhone(String phone);

    void updateLastLoginTime(Long userId, LocalDateTime lastLoginAt);

    UserEntity updateProfile(Long userId, UpdateProfileCommand command);

    record UpdateProfileCommand(
        String nickname,
        String avatarUrl,
        Integer careerStage,
        String currentCity
    ) {
    }
}
