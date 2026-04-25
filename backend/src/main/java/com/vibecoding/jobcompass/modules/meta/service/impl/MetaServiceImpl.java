package com.vibecoding.jobcompass.modules.meta.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.vibecoding.jobcompass.modules.job.entity.JobEntity;
import com.vibecoding.jobcompass.modules.job.mapper.JobMapper;
import com.vibecoding.jobcompass.modules.meta.service.MetaService;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class MetaServiceImpl implements MetaService {

    private final JobMapper jobMapper;

    public MetaServiceImpl(JobMapper jobMapper) {
        this.jobMapper = jobMapper;
    }

    @Override
    public MetaEnumsData getEnums() {
        List<String> cities = selectDistinctNonBlank("city");
        List<String> jobTypes = selectDistinctNonBlank("job_type");
        List<String> experienceLevels = selectDistinctNonBlank("experience_level");
        return new MetaEnumsData(cities, jobTypes, experienceLevels);
    }

    private List<String> selectDistinctNonBlank(String columnName) {
        QueryWrapper<JobEntity> wrapper = Wrappers.query();
        wrapper.select("DISTINCT " + columnName);
        wrapper.eq("source_status", 1);
        wrapper.isNotNull(columnName);
        wrapper.ne(columnName, "");
        wrapper.orderByAsc(columnName);

        return jobMapper.selectObjs(wrapper).stream()
            .map(String::valueOf)
            .collect(Collectors.toList());
    }
}
