package com.vibecoding.jobcompass.modules.audit.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.vibecoding.jobcompass.modules.audit.entity.AuditLogEntity;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface AuditLogMapper extends BaseMapper<AuditLogEntity> {
}
