package com.vibecoding.jobcompass.modules.job.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.vibecoding.jobcompass.modules.job.entity.JobEntity;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface JobMapper extends BaseMapper<JobEntity> {
}
