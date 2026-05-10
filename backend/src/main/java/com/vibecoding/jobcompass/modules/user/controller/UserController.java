package com.vibecoding.jobcompass.modules.user.controller;

import com.vibecoding.jobcompass.common.api.ApiResponse;
import com.vibecoding.jobcompass.common.security.SecurityUtils;
import com.vibecoding.jobcompass.modules.user.entity.UserEntity;
import com.vibecoding.jobcompass.modules.user.service.UserPreferenceService;
import com.vibecoding.jobcompass.modules.user.service.UserService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

@RestController
@RequestMapping("/api/v1/users")
public class UserController {

    private final UserService userService;
    private final UserPreferenceService userPreferenceService;

    public UserController(UserService userService, UserPreferenceService userPreferenceService) {
        this.userService = userService;
        this.userPreferenceService = userPreferenceService;
    }

    @GetMapping("/profile")
    public ApiResponse<Map<String, Object>> getProfile() {
        Long userId = SecurityUtils.getCurrentUserIdOrThrow();
        UserEntity userEntity = userService.getByIdOrThrow(userId);
        return ApiResponse.success(Map.of(
            "userId", userEntity.getId(),
            "nickname", Objects.requireNonNullElse(userEntity.getNickname(), ""),
            "avatarUrl", Objects.requireNonNullElse(userEntity.getAvatarUrl(), ""),
            "careerStage", Objects.requireNonNullElse(userEntity.getCareerStage(), 0),
            "currentCity", Objects.requireNonNullElse(userEntity.getCurrentCity(), "")
        ));
    }

    @PutMapping("/profile")
    public ApiResponse<Map<String, Object>> updateProfile(@Valid @RequestBody ProfileRequest request) {
        Long userId = SecurityUtils.getCurrentUserIdOrThrow();
        UserEntity updatedUser = userService.updateProfile(
            userId,
            new UserService.UpdateProfileCommand(
                request.nickname(),
                request.avatarUrl(),
                request.careerStage(),
                request.currentCity()
            )
        );
        return ApiResponse.success(Map.of(
            "userId", updatedUser.getId(),
            "nickname", Objects.requireNonNullElse(updatedUser.getNickname(), ""),
            "avatarUrl", Objects.requireNonNullElse(updatedUser.getAvatarUrl(), ""),
            "careerStage", Objects.requireNonNullElse(updatedUser.getCareerStage(), 0),
            "currentCity", Objects.requireNonNullElse(updatedUser.getCurrentCity(), "")
        ));
    }

    @GetMapping("/preferences")
    public ApiResponse<Map<String, Object>> getPreferences() {
        Long userId = SecurityUtils.getCurrentUserIdOrThrow();
        UserPreferenceService.UserPreferenceData preferenceData = userPreferenceService.getByUserId(userId);
        Map<String, Object> result = new HashMap<>();
        result.put("preferredCities", preferenceData.preferredCities());
        result.put("preferredJobTypes", preferenceData.preferredJobTypes());
        result.put("expectedSalaryMin", preferenceData.expectedSalaryMin());
        result.put("expectedSalaryMax", preferenceData.expectedSalaryMax());
        result.put("preferredSkills", preferenceData.preferredSkills());
        return ApiResponse.success(result);
    }

    @PutMapping("/preferences")
    public ApiResponse<Map<String, Object>> updatePreferences(@Valid @RequestBody PreferenceRequest request) {
        Long userId = SecurityUtils.getCurrentUserIdOrThrow();
        UserPreferenceService.UserPreferenceData preferenceData = userPreferenceService.saveOrUpdate(
            userId,
            new UserPreferenceService.UpdatePreferenceCommand(
                request.preferredCities(),
                request.preferredJobTypes(),
                request.expectedSalaryMin(),
                request.expectedSalaryMax(),
                request.preferredSkills()
            )
        );
        Map<String, Object> result = new HashMap<>();
        result.put("preferredCities", preferenceData.preferredCities());
        result.put("preferredJobTypes", preferenceData.preferredJobTypes());
        result.put("expectedSalaryMin", preferenceData.expectedSalaryMin());
        result.put("expectedSalaryMax", preferenceData.expectedSalaryMax());
        result.put("preferredSkills", preferenceData.preferredSkills());
        return ApiResponse.success(result);
    }

    public record ProfileRequest(
        String nickname,
        String avatarUrl,
        @Min(value = 0, message = "careerStage不能小于0")
        @Max(value = 2, message = "careerStage不能大于2")
        Integer careerStage,
        String currentCity
    ) {
    }

    public record PreferenceRequest(
        List<String> preferredCities,
        List<String> preferredJobTypes,
        Integer expectedSalaryMin,
        Integer expectedSalaryMax,
        List<String> preferredSkills
    ) {
    }
}
