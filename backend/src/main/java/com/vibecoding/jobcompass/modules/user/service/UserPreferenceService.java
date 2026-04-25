package com.vibecoding.jobcompass.modules.user.service;

import java.util.List;

public interface UserPreferenceService {

    UserPreferenceData getByUserId(Long userId);

    UserPreferenceData saveOrUpdate(Long userId, UpdatePreferenceCommand command);

    record UpdatePreferenceCommand(
        List<String> preferredCities,
        List<String> preferredJobTypes,
        Integer expectedSalaryMin,
        Integer expectedSalaryMax,
        List<String> preferredSkills
    ) {
    }

    record UserPreferenceData(
        List<String> preferredCities,
        List<String> preferredJobTypes,
        Integer expectedSalaryMin,
        Integer expectedSalaryMax,
        List<String> preferredSkills
    ) {
    }
}
