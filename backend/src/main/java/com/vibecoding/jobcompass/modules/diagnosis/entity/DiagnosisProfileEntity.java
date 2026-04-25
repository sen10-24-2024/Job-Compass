package com.vibecoding.jobcompass.modules.diagnosis.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;

import java.time.LocalDateTime;

@TableName("t_diagnosis_profile")
public class DiagnosisProfileEntity {

    @TableId(type = IdType.AUTO)
    private Long id;

    private Long taskId;

    private String coreSkillsJson;

    private String hardRequirementsJson;

    private String softPreferencesJson;

    private String dynamicWeightsJson;

    private String rawResponseJson;

    private LocalDateTime createdAt;

    private LocalDateTime updatedAt;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getTaskId() {
        return taskId;
    }

    public void setTaskId(Long taskId) {
        this.taskId = taskId;
    }

    public String getCoreSkillsJson() {
        return coreSkillsJson;
    }

    public void setCoreSkillsJson(String coreSkillsJson) {
        this.coreSkillsJson = coreSkillsJson;
    }

    public String getHardRequirementsJson() {
        return hardRequirementsJson;
    }

    public void setHardRequirementsJson(String hardRequirementsJson) {
        this.hardRequirementsJson = hardRequirementsJson;
    }

    public String getSoftPreferencesJson() {
        return softPreferencesJson;
    }

    public void setSoftPreferencesJson(String softPreferencesJson) {
        this.softPreferencesJson = softPreferencesJson;
    }

    public String getDynamicWeightsJson() {
        return dynamicWeightsJson;
    }

    public void setDynamicWeightsJson(String dynamicWeightsJson) {
        this.dynamicWeightsJson = dynamicWeightsJson;
    }

    public String getRawResponseJson() {
        return rawResponseJson;
    }

    public void setRawResponseJson(String rawResponseJson) {
        this.rawResponseJson = rawResponseJson;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(LocalDateTime updatedAt) {
        this.updatedAt = updatedAt;
    }
}
