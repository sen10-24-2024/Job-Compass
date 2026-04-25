package com.vibecoding.jobcompass.modules.insight.mapper;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@Mapper
public interface InsightMapper {

    @Select("""
        <script>
        SELECT skill_tags_text AS skillTagsText
        FROM t_job
        WHERE source_status = 1
          AND skill_tags_text IS NOT NULL
          AND TRIM(skill_tags_text) != ''
          <if test="city != null and city != ''">
            AND city = #{city}
          </if>
          <if test="jobType != null and jobType != ''">
            AND job_type = #{jobType}
          </if>
          <if test="experienceLevel != null and experienceLevel != ''">
            AND experience_level = #{experienceLevel}
          </if>
          <if test="recentDays != null and recentDays > 0">
            AND COALESCE(published_at, fetched_at, created_at) <![CDATA[>=]]> DATE_SUB(CURDATE(), INTERVAL #{recentDays} DAY)
          </if>
        ORDER BY updated_at DESC
        LIMIT #{limit}
        </script>
        """)
    List<Map<String, Object>> selectSkillTagTexts(
        @Param("city") String city,
        @Param("jobType") String jobType,
        @Param("experienceLevel") String experienceLevel,
        @Param("recentDays") Integer recentDays,
        @Param("limit") Integer limit
    );

    @Select("""
        <script>
        SELECT COALESCE(NULLIF(TRIM(job_type), ''), '鍏朵粬') AS skillName,
               COUNT(*) AS totalCount
        FROM t_job
        WHERE source_status = 1
          <if test="city != null and city != ''">
            AND city = #{city}
          </if>
          <if test="jobType != null and jobType != ''">
            AND job_type = #{jobType}
          </if>
          <if test="experienceLevel != null and experienceLevel != ''">
            AND experience_level = #{experienceLevel}
          </if>
          <if test="recentDays != null and recentDays > 0">
            AND COALESCE(published_at, fetched_at, created_at) <![CDATA[>=]]> DATE_SUB(CURDATE(), INTERVAL #{recentDays} DAY)
          </if>
        GROUP BY COALESCE(NULLIF(TRIM(job_type), ''), '鍏朵粬')
        ORDER BY totalCount DESC
        LIMIT #{limit}
        </script>
        """)
    List<Map<String, Object>> selectJobTypeHeat(
        @Param("city") String city,
        @Param("jobType") String jobType,
        @Param("experienceLevel") String experienceLevel,
        @Param("recentDays") Integer recentDays,
        @Param("limit") Integer limit
    );

    @Select("""
        <script>
        SELECT
            CASE
                WHEN salaryMid &lt; 10000 THEN '0-10K'
                WHEN salaryMid &lt; 15000 THEN '10K-15K'
                WHEN salaryMid &lt; 20000 THEN '15K-20K'
                WHEN salaryMid &lt; 25000 THEN '20K-25K'
                WHEN salaryMid &lt; 30000 THEN '25K-30K'
                ELSE '30K+'
            END AS rangeLabel,
            COUNT(*) AS totalCount
        FROM (
            SELECT COALESCE((salary_min + salary_max) / 2, salary_max, salary_min) AS salaryMid
            FROM t_job
            WHERE source_status = 1
              AND (salary_min IS NOT NULL OR salary_max IS NOT NULL)
              <if test="city != null and city != ''">
                AND city = #{city}
              </if>
              <if test="jobType != null and jobType != ''">
                AND job_type = #{jobType}
              </if>
              <if test="experienceLevel != null and experienceLevel != ''">
                AND experience_level = #{experienceLevel}
              </if>
              <if test="recentDays != null and recentDays > 0">
                AND COALESCE(published_at, fetched_at, created_at) <![CDATA[>=]]> DATE_SUB(CURDATE(), INTERVAL #{recentDays} DAY)
              </if>
        ) t
        GROUP BY rangeLabel
        </script>
        """)
    List<Map<String, Object>> selectSalaryDistribution(
        @Param("city") String city,
        @Param("jobType") String jobType,
        @Param("experienceLevel") String experienceLevel,
        @Param("recentDays") Integer recentDays
    );

    @Select("""
        <script>
        SELECT DATE_FORMAT(COALESCE(published_at, fetched_at, created_at), '%x-W%v') AS period,
               COUNT(*) AS totalCount
        FROM t_job
        WHERE source_status = 1
          <choose>
            <when test="recentDays != null and recentDays > 0">
              AND COALESCE(published_at, fetched_at, created_at) <![CDATA[>=]]> DATE_SUB(CURDATE(), INTERVAL #{recentDays} DAY)
            </when>
            <otherwise>
              AND COALESCE(published_at, fetched_at, created_at) <![CDATA[>=]]> DATE_SUB(CURDATE(), INTERVAL #{weeks} WEEK)
            </otherwise>
          </choose>
          <if test="city != null and city != ''">
            AND city = #{city}
          </if>
          <if test="jobType != null and jobType != ''">
            AND job_type = #{jobType}
          </if>
          <if test="experienceLevel != null and experienceLevel != ''">
            AND experience_level = #{experienceLevel}
          </if>
        GROUP BY DATE_FORMAT(COALESCE(published_at, fetched_at, created_at), '%x-W%v')
        ORDER BY MIN(COALESCE(published_at, fetched_at, created_at)) ASC
        </script>
        """)
    List<Map<String, Object>> selectJobTrendByWeek(
        @Param("city") String city,
        @Param("jobType") String jobType,
        @Param("experienceLevel") String experienceLevel,
        @Param("recentDays") Integer recentDays,
        @Param("weeks") Integer weeks
    );

    @Select("""
        <script>
        SELECT DATE_FORMAT(COALESCE(published_at, fetched_at, created_at), '%Y-%m') AS period,
               COUNT(*) AS totalCount
        FROM t_job
        WHERE source_status = 1
          <choose>
            <when test="recentDays != null and recentDays > 0">
              AND COALESCE(published_at, fetched_at, created_at) <![CDATA[>=]]> DATE_SUB(CURDATE(), INTERVAL #{recentDays} DAY)
            </when>
            <otherwise>
              AND COALESCE(published_at, fetched_at, created_at) <![CDATA[>=]]> DATE_SUB(CURDATE(), INTERVAL #{months} MONTH)
            </otherwise>
          </choose>
          <if test="city != null and city != ''">
            AND city = #{city}
          </if>
          <if test="jobType != null and jobType != ''">
            AND job_type = #{jobType}
          </if>
          <if test="experienceLevel != null and experienceLevel != ''">
            AND experience_level = #{experienceLevel}
          </if>
        GROUP BY DATE_FORMAT(COALESCE(published_at, fetched_at, created_at), '%Y-%m')
        ORDER BY MIN(COALESCE(published_at, fetched_at, created_at)) ASC
        </script>
        """)
    List<Map<String, Object>> selectJobTrendByMonth(
        @Param("city") String city,
        @Param("jobType") String jobType,
        @Param("experienceLevel") String experienceLevel,
        @Param("recentDays") Integer recentDays,
        @Param("months") Integer months
    );

    @Select("""
        <script>
        SELECT MAX(updated_at)
        FROM t_job
        WHERE source_status = 1
          <if test="city != null and city != ''">
            AND city = #{city}
          </if>
          <if test="jobType != null and jobType != ''">
            AND job_type = #{jobType}
          </if>
          <if test="experienceLevel != null and experienceLevel != ''">
            AND experience_level = #{experienceLevel}
          </if>
          <if test="recentDays != null and recentDays > 0">
            AND COALESCE(published_at, fetched_at, created_at) <![CDATA[>=]]> DATE_SUB(CURDATE(), INTERVAL #{recentDays} DAY)
          </if>
        </script>
        """)
    LocalDateTime selectLatestUpdatedAt(
        @Param("city") String city,
        @Param("jobType") String jobType,
        @Param("experienceLevel") String experienceLevel,
        @Param("recentDays") Integer recentDays
    );
}
