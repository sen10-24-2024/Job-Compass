package com.vibecoding.jobcompass.modules.metrics.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.vibecoding.jobcompass.modules.metrics.entity.MetricEventEntity;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@Mapper
public interface MetricEventMapper extends BaseMapper<MetricEventEntity> {

    @Select("""
        <script>
        SELECT COUNT(*) FROM t_metric_event
        WHERE event_type = #{eventType}
          <if test="startTime != null">
            AND event_time <![CDATA[>=]]> #{startTime}
          </if>
          <if test="endTime != null">
            AND event_time <![CDATA[<=]]> #{endTime}
          </if>
        </script>
        """)
    long countByEventType(
        @Param("eventType") String eventType,
        @Param("startTime") LocalDateTime startTime,
        @Param("endTime") LocalDateTime endTime
    );

    @Select("""
        <script>
        SELECT DATE_FORMAT(event_time, '%Y-%m-%d') AS eventDate,
               event_type AS eventType,
               COUNT(*) AS totalCount
        FROM t_metric_event
        WHERE event_type IN ('DIAGNOSIS_SUBMITTED', 'DIAGNOSIS_COMPLETED')
          <if test="startTime != null">
            AND event_time <![CDATA[>=]]> #{startTime}
          </if>
          <if test="endTime != null">
            AND event_time <![CDATA[<=]]> #{endTime}
          </if>
        GROUP BY DATE_FORMAT(event_time, '%Y-%m-%d'), event_type
        ORDER BY eventDate ASC, eventType ASC
        </script>
        """)
    List<Map<String, Object>> aggregateDailyDiagnosisEvents(
        @Param("startTime") LocalDateTime startTime,
        @Param("endTime") LocalDateTime endTime
    );
}
