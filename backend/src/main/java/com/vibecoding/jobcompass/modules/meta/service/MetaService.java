package com.vibecoding.jobcompass.modules.meta.service;

import java.util.List;

public interface MetaService {

    MetaEnumsData getEnums();

    record MetaEnumsData(
        List<String> cities,
        List<String> jobTypes,
        List<String> experienceLevels
    ) {
    }
}
