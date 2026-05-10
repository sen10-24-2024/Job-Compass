package com.vibecoding.jobcompass.modules.diagnosis.service.impl;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.vibecoding.jobcompass.common.exception.AiServiceException;
import com.vibecoding.jobcompass.common.exception.AiTimeoutException;
import com.vibecoding.jobcompass.common.exception.BusinessException;
import com.vibecoding.jobcompass.common.paging.PageParamUtils;
import com.vibecoding.jobcompass.modules.diagnosis.ai.AiGatewayClient;
import com.vibecoding.jobcompass.modules.diagnosis.entity.ActionPlanItemEntity;
import com.vibecoding.jobcompass.modules.diagnosis.entity.DiagnosisProfileEntity;
import com.vibecoding.jobcompass.modules.diagnosis.entity.DiagnosisReportEntity;
import com.vibecoding.jobcompass.modules.diagnosis.entity.DiagnosisTaskEntity;
import com.vibecoding.jobcompass.modules.diagnosis.mapper.ActionPlanItemMapper;
import com.vibecoding.jobcompass.modules.diagnosis.mapper.DiagnosisProfileMapper;
import com.vibecoding.jobcompass.modules.diagnosis.mapper.DiagnosisReportMapper;
import com.vibecoding.jobcompass.modules.diagnosis.mapper.DiagnosisTaskMapper;
import com.vibecoding.jobcompass.modules.diagnosis.service.DiagnosisService;
import com.vibecoding.jobcompass.modules.diagnosis.service.DiagnosisTaskProcessEvent;
import com.vibecoding.jobcompass.modules.feedback.entity.InterviewFeedbackEntity;
import com.vibecoding.jobcompass.modules.feedback.mapper.InterviewFeedbackMapper;
import com.vibecoding.jobcompass.modules.job.entity.JobEntity;
import com.vibecoding.jobcompass.modules.job.mapper.JobMapper;
import com.vibecoding.jobcompass.modules.metrics.entity.MetricEventEntity;
import com.vibecoding.jobcompass.modules.metrics.mapper.MetricEventMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.concurrent.ThreadLocalRandom;

@Service
public class DiagnosisServiceImpl implements DiagnosisService {

    private static final Logger log = LoggerFactory.getLogger(DiagnosisServiceImpl.class);

    private static final String STATUS_PENDING = "PENDING";
    private static final String STATUS_RUNNING = "RUNNING";
    private static final String STATUS_SUCCESS = "SUCCESS";
    private static final String STATUS_FAILED = "FAILED";
    private static final String STATUS_TIMEOUT = "TIMEOUT";
    private static final String STATUS_CANCELED = "CANCELED";

    private static final String STAGE_PROFILE_EXTRACT = "PROFILE_EXTRACT";
    private static final String STAGE_RESUME_SCORE = "RESUME_SCORE";
    private static final String STAGE_REPORT_GEN = "REPORT_GEN";

    private static final int ESTIMATED_WAIT_SECONDS = 30;
    private static final Duration TASK_STATUS_CACHE_TTL = Duration.ofHours(2);
    private static final Duration TASK_LOCK_TTL = Duration.ofMinutes(10);
    private static final Object LOCAL_TASK_NO_LOCK = new Object();
    private static String localTaskNoDate = "";
    private static int localTaskNoSeq = 0;

    private final DiagnosisTaskMapper diagnosisTaskMapper;
    private final DiagnosisProfileMapper diagnosisProfileMapper;
    private final DiagnosisReportMapper diagnosisReportMapper;
    private final ActionPlanItemMapper actionPlanItemMapper;
    private final JobMapper jobMapper;
    private final MetricEventMapper metricEventMapper;
    private final InterviewFeedbackMapper interviewFeedbackMapper;
    private final ObjectMapper objectMapper;
    private final StringRedisTemplate stringRedisTemplate;
    private final AiGatewayClient aiGatewayClient;
    private final ApplicationEventPublisher applicationEventPublisher;

    public DiagnosisServiceImpl(
        DiagnosisTaskMapper diagnosisTaskMapper,
        DiagnosisProfileMapper diagnosisProfileMapper,
        DiagnosisReportMapper diagnosisReportMapper,
        ActionPlanItemMapper actionPlanItemMapper,
        JobMapper jobMapper,
        MetricEventMapper metricEventMapper,
        InterviewFeedbackMapper interviewFeedbackMapper,
        ObjectMapper objectMapper,
        StringRedisTemplate stringRedisTemplate,
        AiGatewayClient aiGatewayClient,
        ApplicationEventPublisher applicationEventPublisher
    ) {
        this.diagnosisTaskMapper = diagnosisTaskMapper;
        this.diagnosisProfileMapper = diagnosisProfileMapper;
        this.diagnosisReportMapper = diagnosisReportMapper;
        this.actionPlanItemMapper = actionPlanItemMapper;
        this.jobMapper = jobMapper;
        this.metricEventMapper = metricEventMapper;
        this.interviewFeedbackMapper = interviewFeedbackMapper;
        this.objectMapper = objectMapper;
        this.stringRedisTemplate = stringRedisTemplate;
        this.aiGatewayClient = aiGatewayClient;
        this.applicationEventPublisher = applicationEventPublisher;
    }

    @Override
    @Transactional
    public CreateTaskResult createTask(Long userId, CreateTaskCommand command) {
        if (command.jobId() == null && !StringUtils.hasText(command.jdText())) {
            throw new BusinessException("B1001", "jobId or jdText is required");
        }
        if (!StringUtils.hasText(command.resumeText()) || command.resumeText().trim().length() < 30) {
            throw new BusinessException("B1001", "resumeText is too short");
        }

        String jdInputText = resolveJdInputText(command.jobId(), command.jdText());
        String resumeText = command.resumeText().trim();
        String requestHash = buildRequestHash(userId, command.jobId(), jdInputText, resumeText, command.clientRequestId());

        DiagnosisTaskEntity existed = diagnosisTaskMapper.selectOne(
            Wrappers.<DiagnosisTaskEntity>lambdaQuery()
                .eq(DiagnosisTaskEntity::getUserId, userId)
                .eq(DiagnosisTaskEntity::getRequestHash, requestHash)
                .orderByDesc(DiagnosisTaskEntity::getCreatedAt)
                .last("LIMIT 1")
        );
        if (existed != null) {
            cacheTaskStatus(toTaskStatusData(existed, resolveReportId(existed.getId(), existed.getStatus())), userId);
            return new CreateTaskResult(existed.getTaskNo(), existed.getStatus(), estimateWaitSeconds(existed.getStatus()));
        }

        LocalDateTime now = LocalDateTime.now();
        DiagnosisTaskEntity taskEntity = new DiagnosisTaskEntity();
        taskEntity.setTaskNo(generateTaskNo());
        taskEntity.setUserId(userId);
        taskEntity.setTargetJobId(command.jobId());
        taskEntity.setJdInputText(jdInputText);
        taskEntity.setResumeText(resumeText);
        taskEntity.setResumeTextExpiresAt(now.plusDays(180));
        taskEntity.setIsResumeCleaned(0);
        taskEntity.setDetectedJobType(inferJobType(jdInputText));
        taskEntity.setRequestHash(requestHash);
        taskEntity.setStatus(STATUS_PENDING);
        taskEntity.setCurrentStage(STAGE_PROFILE_EXTRACT);
        taskEntity.setProgressPercent(0);
        taskEntity.setAiProvider(aiGatewayClient.provider());
        taskEntity.setAiModel(aiGatewayClient.model());
        taskEntity.setRetryCount(0);
        taskEntity.setSubmittedAt(now);

        try {
            diagnosisTaskMapper.insert(taskEntity);
        } catch (DuplicateKeyException ex) {
            DiagnosisTaskEntity duplicate = diagnosisTaskMapper.selectOne(
                Wrappers.<DiagnosisTaskEntity>lambdaQuery()
                    .eq(DiagnosisTaskEntity::getUserId, userId)
                    .eq(DiagnosisTaskEntity::getRequestHash, requestHash)
                    .orderByDesc(DiagnosisTaskEntity::getCreatedAt)
                    .last("LIMIT 1")
            );
            if (duplicate != null) {
                return new CreateTaskResult(duplicate.getTaskNo(), duplicate.getStatus(), estimateWaitSeconds(duplicate.getStatus()));
            }
            throw ex;
        }

        recordMetricEvent("DIAGNOSIS_SUBMITTED", userId, taskEntity.getId(), Map.of("taskNo", taskEntity.getTaskNo()));
        cacheTaskStatus(new TaskStatusData(taskEntity.getTaskNo(), STATUS_PENDING, STAGE_PROFILE_EXTRACT, 0, null, null, null), userId);
        applicationEventPublisher.publishEvent(new DiagnosisTaskProcessEvent(taskEntity.getId()));

        log.info("operation:{} user:{} result:{}", "DIAGNOSIS_CREATE_TASK", userId, "SUCCESS");
        return new CreateTaskResult(taskEntity.getTaskNo(), STATUS_PENDING, ESTIMATED_WAIT_SECONDS);
    }

    @Override
    public TaskStatusData taskStatus(Long userId, String taskNo) {
        TaskStatusData cached = loadTaskStatusFromCache(taskNo, userId);
        if (cached != null) {
            return cached;
        }

        DiagnosisTaskEntity taskEntity = getTaskOrThrow(userId, taskNo);
        TaskStatusData status = toTaskStatusData(taskEntity, resolveReportId(taskEntity.getId(), taskEntity.getStatus()));
        cacheTaskStatus(status, userId);
        return status;
    }

    @Override
    @Transactional
    public void cancelTask(Long userId, String taskNo) {
        DiagnosisTaskEntity taskEntity = getTaskOrThrow(userId, taskNo);
        if (!STATUS_PENDING.equals(taskEntity.getStatus()) && !STATUS_RUNNING.equals(taskEntity.getStatus())) {
            throw new BusinessException("B1002", "Current task status cannot be canceled");
        }

        DiagnosisTaskEntity updateTask = new DiagnosisTaskEntity();
        updateTask.setStatus(STATUS_CANCELED);
        updateTask.setCurrentStage(taskEntity.getCurrentStage());
        updateTask.setProgressPercent(taskEntity.getProgressPercent());
        updateTask.setFinishedAt(LocalDateTime.now());

        int updated = diagnosisTaskMapper.update(
            updateTask,
            Wrappers.<DiagnosisTaskEntity>lambdaUpdate()
                .eq(DiagnosisTaskEntity::getId, taskEntity.getId())
                .in(DiagnosisTaskEntity::getStatus, STATUS_PENDING, STATUS_RUNNING)
        );
        if (updated <= 0) {
            throw new BusinessException("B1002", "Current task status cannot be canceled");
        }

        cacheTaskStatus(new TaskStatusData(taskEntity.getTaskNo(), STATUS_CANCELED, taskEntity.getCurrentStage(), taskEntity.getProgressPercent(), null, null, null), userId);
        log.info("operation:{} user:{} result:{}", "DIAGNOSIS_CANCEL_TASK", userId, "SUCCESS");
    }

    @Override
    @Transactional
    public RetryTaskResult retryTask(Long userId, String taskNo) {
        DiagnosisTaskEntity sourceTask = getTaskWithContentOrThrow(userId, taskNo);
        if (!STATUS_FAILED.equals(sourceTask.getStatus()) && !STATUS_TIMEOUT.equals(sourceTask.getStatus())) {
            throw new BusinessException("B1002", "Only failed/timeout tasks can be retried");
        }
        if (!StringUtils.hasText(sourceTask.getResumeText()) || !StringUtils.hasText(sourceTask.getJdInputText())) {
            throw new BusinessException("B1001", "Task source text has been cleaned and cannot be retried");
        }

        LocalDateTime now = LocalDateTime.now();
        DiagnosisTaskEntity retryTask = new DiagnosisTaskEntity();
        retryTask.setTaskNo(generateTaskNo());
        retryTask.setUserId(userId);
        retryTask.setTargetJobId(sourceTask.getTargetJobId());
        retryTask.setJdInputText(sourceTask.getJdInputText());
        retryTask.setResumeText(sourceTask.getResumeText());
        retryTask.setResumeTextExpiresAt(now.plusDays(180));
        retryTask.setIsResumeCleaned(0);
        retryTask.setDetectedJobType(sourceTask.getDetectedJobType());
        retryTask.setRequestHash(buildRetryHash(sourceTask.getRequestHash()));
        retryTask.setStatus(STATUS_PENDING);
        retryTask.setCurrentStage(STAGE_PROFILE_EXTRACT);
        retryTask.setProgressPercent(0);
        retryTask.setAiProvider(aiGatewayClient.provider());
        retryTask.setAiModel(aiGatewayClient.model());
        retryTask.setRetryCount((sourceTask.getRetryCount() == null ? 0 : sourceTask.getRetryCount()) + 1);
        retryTask.setSubmittedAt(now);

        diagnosisTaskMapper.insert(retryTask);
        recordMetricEvent("DIAGNOSIS_SUBMITTED", userId, retryTask.getId(), Map.of("taskNo", retryTask.getTaskNo(), "retry", true));
        cacheTaskStatus(new TaskStatusData(retryTask.getTaskNo(), STATUS_PENDING, STAGE_PROFILE_EXTRACT, 0, null, null, null), userId);
        applicationEventPublisher.publishEvent(new DiagnosisTaskProcessEvent(retryTask.getId()));

        log.info("operation:{} user:{} result:{}", "DIAGNOSIS_RETRY_TASK", userId, "SUCCESS");
        return new RetryTaskResult(retryTask.getTaskNo(), retryTask.getStatus());
    }

    @Override
    public ReportPageData listReports(Long userId, ReportQuery query) {
        int pageNo = PageParamUtils.normalizePageNo(query.pageNo());
        int pageSize = PageParamUtils.normalizePageSize(query.pageSize());

        Set<Long> taskIdFilter = null;
        if (StringUtils.hasText(query.jobType())) {
            List<Long> ids = diagnosisTaskMapper.selectList(
                Wrappers.<DiagnosisTaskEntity>lambdaQuery()
                    .eq(DiagnosisTaskEntity::getUserId, userId)
                    .eq(DiagnosisTaskEntity::getDetectedJobType, query.jobType().trim())
                    .select(DiagnosisTaskEntity::getId)
            ).stream().map(DiagnosisTaskEntity::getId).toList();
            if (ids.isEmpty()) {
                return new ReportPageData(List.of(), pageNo, pageSize, 0);
            }
            taskIdFilter = new LinkedHashSet<>(ids);
        }

        LocalDateTime startDateTime = query.startDate() != null ? query.startDate().atStartOfDay() : null;
        LocalDateTime endDateTime = query.endDate() != null ? query.endDate().plusDays(1).atStartOfDay() : null;

        Page<DiagnosisReportEntity> page = diagnosisReportMapper.selectPage(
            Page.of(pageNo, pageSize),
            Wrappers.<DiagnosisReportEntity>lambdaQuery()
                .eq(DiagnosisReportEntity::getUserId, userId)
                .ge(startDateTime != null, DiagnosisReportEntity::getGeneratedAt, startDateTime)
                .lt(endDateTime != null, DiagnosisReportEntity::getGeneratedAt, endDateTime)
                .in(taskIdFilter != null, DiagnosisReportEntity::getTaskId, taskIdFilter)
                .orderByDesc(DiagnosisReportEntity::getGeneratedAt)
                .select(
                    DiagnosisReportEntity::getId,
                    DiagnosisReportEntity::getTaskId,
                    DiagnosisReportEntity::getOverallScore,
                    DiagnosisReportEntity::getMatchLevel,
                    DiagnosisReportEntity::getGeneratedAt
                )
        );

        Map<Long, String> taskNoMap = Map.of();
        if (!page.getRecords().isEmpty()) {
            List<Long> taskIds = page.getRecords().stream().map(DiagnosisReportEntity::getTaskId).filter(Objects::nonNull).distinct().toList();
            taskNoMap = diagnosisTaskMapper.selectBatchIds(taskIds).stream()
                .collect(LinkedHashMap::new, (map, task) -> map.put(task.getId(), task.getTaskNo()), LinkedHashMap::putAll);
        }

        Map<Long, String> resolvedTaskNoMap = taskNoMap;
        List<ReportListItem> list = page.getRecords().stream()
            .map(report -> new ReportListItem(
                report.getId(),
                resolvedTaskNoMap.getOrDefault(report.getTaskId(), ""),
                defaultDecimal(report.getOverallScore()),
                Objects.toString(report.getMatchLevel(), "UNKNOWN"),
                report.getGeneratedAt()
            ))
            .toList();

        return new ReportPageData(list, page.getCurrent(), page.getSize(), page.getTotal());
    }

    @Override
    public ReportDetailData reportDetail(Long userId, Long reportId) {
        DiagnosisReportEntity reportEntity = getReportOrThrow(userId, reportId);
        DiagnosisTaskEntity taskEntity = diagnosisTaskMapper.selectById(reportEntity.getTaskId());
        if (taskEntity == null || !Objects.equals(taskEntity.getUserId(), userId)) {
            throw new BusinessException("A0404", "Task not found");
        }

        DiagnosisProfileEntity profileEntity = diagnosisProfileMapper.selectOne(
            Wrappers.<DiagnosisProfileEntity>lambdaQuery()
                .eq(DiagnosisProfileEntity::getTaskId, reportEntity.getTaskId())
                .last("LIMIT 1")
        );

        Map<String, BigDecimal> scores = new LinkedHashMap<>();
        scores.put("overall", defaultDecimal(reportEntity.getOverallScore()));
        scores.put("skill", defaultDecimal(reportEntity.getSkillScore()));
        scores.put("experience", defaultDecimal(reportEntity.getExperienceScore()));
        scores.put("education", defaultDecimal(reportEntity.getEducationScore()));
        scores.put("project", defaultDecimal(reportEntity.getProjectScore()));

        Object dynamicWeights = profileEntity == null
            ? defaultDynamicWeights()
            : parseJsonOrDefault(profileEntity.getDynamicWeightsJson(), defaultDynamicWeights());

        return new ReportDetailData(
            reportEntity.getId(),
            taskEntity.getTaskNo(),
            scores,
            dynamicWeights,
            parseJsonOrDefault(reportEntity.getEvidenceChainJson(), List.of()),
            parseJsonOrDefault(reportEntity.getGapItemsJson(), List.of()),
            parseJsonOrDefault(reportEntity.getRecommendationJson(), List.of()),
            actionPlan(userId, reportId),
            Objects.toString(reportEntity.getSummaryText(), ""),
            Objects.toString(reportEntity.getMatchLevel(), "UNKNOWN"),
            reportEntity.getGeneratedAt()
        );
    }

    @Override
    @Transactional
    public void deleteReport(Long userId, Long reportId) {
        DiagnosisReportEntity reportEntity = getReportOrThrow(userId, reportId);

        interviewFeedbackMapper.update(
            null,
            Wrappers.<InterviewFeedbackEntity>lambdaUpdate()
                .set(InterviewFeedbackEntity::getReportId, null)
                .eq(InterviewFeedbackEntity::getUserId, userId)
                .eq(InterviewFeedbackEntity::getReportId, reportId)
        );

        int affected = diagnosisReportMapper.deleteById(reportEntity.getId());
        if (affected <= 0) {
            throw new BusinessException("A0404", "Report not found");
        }

        log.info("operation:{} user:{} result:{}", "DIAGNOSIS_DELETE_REPORT", userId, "SUCCESS");
    }

    @Override
    public List<ActionPlanItemData> actionPlan(Long userId, Long reportId) {
        getReportOrThrow(userId, reportId);
        return actionPlanItemMapper.selectList(
            Wrappers.<ActionPlanItemEntity>lambdaQuery()
                .eq(ActionPlanItemEntity::getReportId, reportId)
                .eq(ActionPlanItemEntity::getUserId, userId)
                .orderByAsc(ActionPlanItemEntity::getDayNo)
                .orderByAsc(ActionPlanItemEntity::getSortOrder)
                .orderByAsc(ActionPlanItemEntity::getId)
        ).stream().map(this::toActionPlanItemData).toList();
    }

    @Override
    @Transactional
    public ActionPlanItemData updateActionStatus(Long userId, Long reportId, Long itemId, Integer status) {
        if (status == null || (status != 0 && status != 1 && status != 2)) {
            throw new BusinessException("A0400", "status only supports 0/1/2");
        }

        getReportOrThrow(userId, reportId);
        ActionPlanItemEntity actionItem = actionPlanItemMapper.selectOne(
            Wrappers.<ActionPlanItemEntity>lambdaQuery()
                .eq(ActionPlanItemEntity::getId, itemId)
                .eq(ActionPlanItemEntity::getReportId, reportId)
                .eq(ActionPlanItemEntity::getUserId, userId)
                .last("LIMIT 1")
        );
        if (actionItem == null) {
            throw new BusinessException("A0404", "Action plan item not found");
        }

        ActionPlanItemEntity updateEntity = new ActionPlanItemEntity();
        updateEntity.setId(actionItem.getId());
        updateEntity.setStatus(status);
        actionPlanItemMapper.updateById(updateEntity);

        ActionPlanItemEntity latest = actionPlanItemMapper.selectById(actionItem.getId());
        log.info("operation:{} user:{} result:{}", "DIAGNOSIS_UPDATE_ACTION_STATUS", userId, "SUCCESS");
        return toActionPlanItemData(latest);
    }

    @Transactional
    public int cleanupExpiredResumeText() {
        DiagnosisTaskEntity updateTask = new DiagnosisTaskEntity();
        updateTask.setResumeText(null);
        updateTask.setJdInputText(null);
        updateTask.setIsResumeCleaned(1);

        return diagnosisTaskMapper.update(
            updateTask,
            Wrappers.<DiagnosisTaskEntity>lambdaUpdate()
                .lt(DiagnosisTaskEntity::getResumeTextExpiresAt, LocalDateTime.now())
                .eq(DiagnosisTaskEntity::getIsResumeCleaned, 0)
        );
    }

    public void processTaskAsync(Long taskId) {
        DiagnosisTaskEntity task = getTaskWithContentById(taskId);
        if (task == null) {
            return;
        }

        String lockKey = buildTaskLockKey(task.getTaskNo());
        String lockValue = String.valueOf(System.nanoTime()) + ThreadLocalRandom.current().nextInt(1000);
        boolean acquired;
        try {
            acquired = Boolean.TRUE.equals(stringRedisTemplate.opsForValue().setIfAbsent(lockKey, lockValue, TASK_LOCK_TTL));
        } catch (Exception ex) {
            acquired = true;
        }
        if (!acquired) {
            return;
        }

        try {
            processTask(task);
        } finally {
            try {
                String val = stringRedisTemplate.opsForValue().get(lockKey);
                if (Objects.equals(lockValue, val)) {
                    stringRedisTemplate.delete(lockKey);
                }
            } catch (Exception ex) {
                log.warn("release task lock failed, taskNo={}, message={}", task.getTaskNo(), ex.getMessage());
            }
        }
    }

    private void processTask(DiagnosisTaskEntity task) {
        if (task == null || !STATUS_PENDING.equals(task.getStatus())) {
            return;
        }

        DiagnosisTaskEntity runningTask = new DiagnosisTaskEntity();
        runningTask.setStatus(STATUS_RUNNING);
        runningTask.setStartedAt(LocalDateTime.now());
        runningTask.setCurrentStage(STAGE_PROFILE_EXTRACT);
        runningTask.setProgressPercent(10);
        runningTask.setErrorCode(null);
        runningTask.setErrorMessage(null);
        int runningUpdated = diagnosisTaskMapper.update(
            runningTask,
            Wrappers.<DiagnosisTaskEntity>lambdaUpdate()
                .eq(DiagnosisTaskEntity::getId, task.getId())
                .eq(DiagnosisTaskEntity::getStatus, STATUS_PENDING)
        );
        if (runningUpdated <= 0) {
            return;
        }

        DiagnosisTaskEntity taskWithContent = getTaskWithContentById(task.getId());
        if (taskWithContent == null) {
            return;
        }

        try {
            updateTaskStage(taskWithContent.getId(), STAGE_PROFILE_EXTRACT, 15);

            AiGatewayClient.ProfileResult profileResult = aiGatewayClient.analyzeProfile(
                taskWithContent.getJdInputText(),
                taskWithContent.getResumeText(),
                taskWithContent.getDetectedJobType()
            );

            DiagnosisProfileEntity profileEntity = diagnosisProfileMapper.selectOne(
                Wrappers.<DiagnosisProfileEntity>lambdaQuery()
                    .eq(DiagnosisProfileEntity::getTaskId, taskWithContent.getId())
                    .last("LIMIT 1")
            );
            if (profileEntity == null) {
                profileEntity = new DiagnosisProfileEntity();
                profileEntity.setTaskId(taskWithContent.getId());
            }
            profileEntity.setCoreSkillsJson(objectMapper.writeValueAsString(profileResult.coreSkills()));
            profileEntity.setHardRequirementsJson(objectMapper.writeValueAsString(profileResult.hardRequirements()));
            profileEntity.setSoftPreferencesJson(objectMapper.writeValueAsString(profileResult.softPreferences()));
            profileEntity.setDynamicWeightsJson(objectMapper.writeValueAsString(profileResult.dynamicWeights()));
            profileEntity.setRawResponseJson(objectMapper.writeValueAsString(profileResult.rawResponse()));
            if (profileEntity.getId() == null) {
                diagnosisProfileMapper.insert(profileEntity);
            } else {
                diagnosisProfileMapper.updateById(profileEntity);
            }

            updateTaskStage(taskWithContent.getId(), STAGE_RESUME_SCORE, 35);

            AiGatewayClient.ReportResult reportResult = aiGatewayClient.analyzeReport(
                taskWithContent.getJdInputText(),
                taskWithContent.getResumeText(),
                profileResult
            );

            DiagnosisReportEntity reportEntity = new DiagnosisReportEntity();
            reportEntity.setTaskId(taskWithContent.getId());
            reportEntity.setUserId(taskWithContent.getUserId());
            reportEntity.setJobId(taskWithContent.getTargetJobId());
            reportEntity.setOverallScore(defaultDecimal(reportResult.overallScore()));
            reportEntity.setSkillScore(defaultDecimal(reportResult.skillScore()));
            reportEntity.setExperienceScore(defaultDecimal(reportResult.experienceScore()));
            reportEntity.setEducationScore(defaultDecimal(reportResult.educationScore()));
            reportEntity.setProjectScore(defaultDecimal(reportResult.projectScore()));
            reportEntity.setMatchLevel(reportResult.matchLevel());
            reportEntity.setSummaryText(reportResult.summaryText());
            reportEntity.setEvidenceChainJson(objectMapper.writeValueAsString(reportResult.evidenceChain()));
            reportEntity.setGapItemsJson(objectMapper.writeValueAsString(reportResult.gapItems()));
            reportEntity.setRecommendationJson(objectMapper.writeValueAsString(reportResult.recommendations()));
            reportEntity.setRawResponseJson(objectMapper.writeValueAsString(reportResult.rawResponse()));
            reportEntity.setGeneratedAt(LocalDateTime.now());
            reportEntity.setIsDeleted(0);
            diagnosisReportMapper.insert(reportEntity);

            updateTaskStage(taskWithContent.getId(), STAGE_REPORT_GEN, 70);

            if (reportResult.actionPlans() != null) {
                for (AiGatewayClient.ActionPlanDraft draft : reportResult.actionPlans()) {
                    ActionPlanItemEntity itemEntity = new ActionPlanItemEntity();
                    itemEntity.setReportId(reportEntity.getId());
                    itemEntity.setUserId(taskWithContent.getUserId());
                    itemEntity.setDayNo(draft.dayNo());
                    itemEntity.setPriorityLevel(draft.priorityLevel());
                    itemEntity.setTaskTitle(draft.taskTitle());
                    itemEntity.setTaskDetail(draft.taskDetail());
                    itemEntity.setEstimatedMinutes(draft.estimatedMinutes());
                    itemEntity.setEvidenceRef(draft.evidenceRef());
                    itemEntity.setAcceptanceCriteria(draft.acceptanceCriteria());
                    itemEntity.setStatus(0);
                    itemEntity.setSortOrder(draft.sortOrder());
                    actionPlanItemMapper.insert(itemEntity);
                }
            }

            updateTaskStage(taskWithContent.getId(), STAGE_REPORT_GEN, 90);

            DiagnosisTaskEntity successTask = new DiagnosisTaskEntity();
            successTask.setStatus(STATUS_SUCCESS);
            successTask.setCurrentStage(STAGE_REPORT_GEN);
            successTask.setProgressPercent(100);
            successTask.setFinishedAt(LocalDateTime.now());
            successTask.setErrorCode(null);
            successTask.setErrorMessage(null);
            diagnosisTaskMapper.update(
                successTask,
                Wrappers.<DiagnosisTaskEntity>lambdaUpdate()
                    .eq(DiagnosisTaskEntity::getId, taskWithContent.getId())
                    .eq(DiagnosisTaskEntity::getStatus, STATUS_RUNNING)
            );

            TaskStatusData statusData = new TaskStatusData(
                taskWithContent.getTaskNo(),
                STATUS_SUCCESS,
                STAGE_REPORT_GEN,
                100,
                reportEntity.getId(),
                null,
                null
            );
            cacheTaskStatus(statusData, taskWithContent.getUserId());
            recordMetricEvent(
                "DIAGNOSIS_COMPLETED",
                taskWithContent.getUserId(),
                taskWithContent.getId(),
                Map.of("taskNo", taskWithContent.getTaskNo(), "status", STATUS_SUCCESS, "reportId", reportEntity.getId())
            );
            log.info("operation:{} user:{} result:{}", "DIAGNOSIS_PROCESS_TASK", taskWithContent.getUserId(), "SUCCESS");
        } catch (AiTimeoutException ex) {
            handleTaskFailed(taskWithContent, STATUS_TIMEOUT, "C2002", truncateErrorMessage(ex.getMessage()), ex);
        } catch (AiServiceException ex) {
            String code = StringUtils.hasText(ex.getCode()) ? ex.getCode() : "C2001";
            handleTaskFailed(taskWithContent, STATUS_FAILED, code, truncateErrorMessage(ex.getMessage()), ex);
        } catch (Exception ex) {
            handleTaskFailed(taskWithContent, STATUS_FAILED, "B2001", "Internal processing error", ex);
        }
    }

    private void handleTaskFailed(DiagnosisTaskEntity task, String status, String errorCode, String errorMessage, Exception ex) {
        DiagnosisTaskEntity failedTask = new DiagnosisTaskEntity();
        failedTask.setStatus(status);
        failedTask.setCurrentStage(STAGE_REPORT_GEN);
        failedTask.setProgressPercent(100);
        failedTask.setFinishedAt(LocalDateTime.now());
        failedTask.setErrorCode(errorCode);
        failedTask.setErrorMessage(errorMessage);
        diagnosisTaskMapper.update(
            failedTask,
            Wrappers.<DiagnosisTaskEntity>lambdaUpdate()
                .eq(DiagnosisTaskEntity::getId, task.getId())
                .in(DiagnosisTaskEntity::getStatus, STATUS_PENDING, STATUS_RUNNING)
        );

        cacheTaskStatus(new TaskStatusData(task.getTaskNo(), status, STAGE_REPORT_GEN, 100, null, errorCode, errorMessage), task.getUserId());
        recordMetricEvent(
            "DIAGNOSIS_FAILED",
            task.getUserId(),
            task.getId(),
            Map.of("taskNo", task.getTaskNo(), "status", status, "errorCode", errorCode)
        );
        log.error("diagnosis task failed, taskNo={}, code={}, message={}", task.getTaskNo(), errorCode, errorMessage, ex);
    }

    private DiagnosisTaskEntity getTaskOrThrow(Long userId, String taskNo) {
        DiagnosisTaskEntity taskEntity = diagnosisTaskMapper.selectOne(
            Wrappers.<DiagnosisTaskEntity>lambdaQuery()
                .eq(DiagnosisTaskEntity::getTaskNo, taskNo)
                .eq(DiagnosisTaskEntity::getUserId, userId)
                .last("LIMIT 1")
        );
        if (taskEntity == null) {
            throw new BusinessException("A0404", "Task not found");
        }
        return taskEntity;
    }

    private DiagnosisTaskEntity getTaskWithContentOrThrow(Long userId, String taskNo) {
        DiagnosisTaskEntity taskEntity = diagnosisTaskMapper.selectOne(
            Wrappers.<DiagnosisTaskEntity>lambdaQuery()
                .eq(DiagnosisTaskEntity::getTaskNo, taskNo)
                .eq(DiagnosisTaskEntity::getUserId, userId)
                .select(
                    DiagnosisTaskEntity::getId,
                    DiagnosisTaskEntity::getTaskNo,
                    DiagnosisTaskEntity::getUserId,
                    DiagnosisTaskEntity::getTargetJobId,
                    DiagnosisTaskEntity::getJdInputText,
                    DiagnosisTaskEntity::getResumeText,
                    DiagnosisTaskEntity::getResumeTextExpiresAt,
                    DiagnosisTaskEntity::getIsResumeCleaned,
                    DiagnosisTaskEntity::getDetectedJobType,
                    DiagnosisTaskEntity::getRequestHash,
                    DiagnosisTaskEntity::getStatus,
                    DiagnosisTaskEntity::getCurrentStage,
                    DiagnosisTaskEntity::getProgressPercent,
                    DiagnosisTaskEntity::getAiProvider,
                    DiagnosisTaskEntity::getAiModel,
                    DiagnosisTaskEntity::getRetryCount,
                    DiagnosisTaskEntity::getErrorCode,
                    DiagnosisTaskEntity::getErrorMessage,
                    DiagnosisTaskEntity::getSubmittedAt,
                    DiagnosisTaskEntity::getStartedAt,
                    DiagnosisTaskEntity::getFinishedAt
                )
                .last("LIMIT 1")
        );
        if (taskEntity == null) {
            throw new BusinessException("A0404", "Task not found");
        }
        return taskEntity;
    }

    private DiagnosisTaskEntity getTaskWithContentById(Long taskId) {
        return diagnosisTaskMapper.selectOne(
            Wrappers.<DiagnosisTaskEntity>lambdaQuery()
                .eq(DiagnosisTaskEntity::getId, taskId)
                .select(
                    DiagnosisTaskEntity::getId,
                    DiagnosisTaskEntity::getTaskNo,
                    DiagnosisTaskEntity::getUserId,
                    DiagnosisTaskEntity::getTargetJobId,
                    DiagnosisTaskEntity::getJdInputText,
                    DiagnosisTaskEntity::getResumeText,
                    DiagnosisTaskEntity::getResumeTextExpiresAt,
                    DiagnosisTaskEntity::getIsResumeCleaned,
                    DiagnosisTaskEntity::getDetectedJobType,
                    DiagnosisTaskEntity::getRequestHash,
                    DiagnosisTaskEntity::getStatus,
                    DiagnosisTaskEntity::getCurrentStage,
                    DiagnosisTaskEntity::getProgressPercent,
                    DiagnosisTaskEntity::getAiProvider,
                    DiagnosisTaskEntity::getAiModel,
                    DiagnosisTaskEntity::getRetryCount,
                    DiagnosisTaskEntity::getErrorCode,
                    DiagnosisTaskEntity::getErrorMessage,
                    DiagnosisTaskEntity::getSubmittedAt,
                    DiagnosisTaskEntity::getStartedAt,
                    DiagnosisTaskEntity::getFinishedAt
                )
                .last("LIMIT 1")
        );
    }

    private DiagnosisReportEntity getReportOrThrow(Long userId, Long reportId) {
        DiagnosisReportEntity reportEntity = diagnosisReportMapper.selectById(reportId);
        if (reportEntity == null || !Objects.equals(reportEntity.getUserId(), userId)) {
            throw new BusinessException("A0404", "Report not found");
        }
        return reportEntity;
    }

    private void updateTaskStage(Long taskId, String stage, Integer progress) {
        DiagnosisTaskEntity updateTask = new DiagnosisTaskEntity();
        updateTask.setCurrentStage(stage);
        updateTask.setProgressPercent(progress);
        diagnosisTaskMapper.update(
            updateTask,
            Wrappers.<DiagnosisTaskEntity>lambdaUpdate()
                .eq(DiagnosisTaskEntity::getId, taskId)
                .eq(DiagnosisTaskEntity::getStatus, STATUS_RUNNING)
        );
    }

    private TaskStatusData toTaskStatusData(DiagnosisTaskEntity task, Long reportId) {
        return new TaskStatusData(
            task.getTaskNo(),
            task.getStatus(),
            task.getCurrentStage(),
            task.getProgressPercent(),
            reportId,
            task.getErrorCode(),
            task.getErrorMessage()
        );
    }

    private String resolveJdInputText(Long jobId, String jdText) {
        if (StringUtils.hasText(jdText)) {
            return jdText.trim();
        }
        if (jobId == null) {
            throw new BusinessException("B1001", "jobId or jdText is required");
        }

        JobEntity jobEntity = jobMapper.selectOne(
            Wrappers.<JobEntity>lambdaQuery()
                .eq(JobEntity::getId, jobId)
                .select(
                    JobEntity::getId,
                    JobEntity::getSourceStatus,
                    JobEntity::getTitle,
                    JobEntity::getJdText,
                    JobEntity::getRequirementText
                )
                .last("LIMIT 1")
        );
        if (jobEntity == null || !Objects.equals(jobEntity.getSourceStatus(), 1)) {
            throw new BusinessException("A0404", "Target job not found");
        }
        if (StringUtils.hasText(jobEntity.getJdText())) {
            return jobEntity.getJdText();
        }
        if (StringUtils.hasText(jobEntity.getRequirementText())) {
            return jobEntity.getRequirementText();
        }
        if (StringUtils.hasText(jobEntity.getTitle())) {
            return jobEntity.getTitle();
        }
        throw new BusinessException("B1001", "Target job has no usable JD text");
    }

    private String inferJobType(String jdText) {
        if (!StringUtils.hasText(jdText)) {
            return "GENERAL";
        }
        String lower = jdText.toLowerCase(Locale.ROOT);
        if (lower.contains("java") || lower.contains("spring") || lower.contains("\u540e\u7aef") || lower.contains("backend")) {
            return "BACKEND";
        }
        if (lower.contains("vue") || lower.contains("react") || lower.contains("\u524d\u7aef") || lower.contains("frontend")) {
            return "FRONTEND";
        }
        if (lower.contains("\u7b97\u6cd5") || lower.contains("machine learning") || lower.contains("deep learning") || lower.contains("ai engineer")) {
            return "ALGORITHM";
        }
        if (lower.contains("\u6d4b\u8bd5") || lower.contains("qa") || lower.contains("quality assurance")) {
            return "TEST";
        }
        if (lower.contains("ui\u8bbe\u8ba1") || lower.contains("ux\u8bbe\u8ba1") || lower.contains("\u89c6\u89c9\u8bbe\u8ba1") || lower.contains("\u4ea4\u4e92\u8bbe\u8ba1")
            || lower.contains("figma") || lower.contains("sketch") || lower.contains("photoshop")
            || lower.contains("ui/ux") || lower.contains("ux/ui") || lower.contains("\u8bbe\u8ba1\u5e08")) {
            return "DESIGN";
        }
        if (lower.contains("\u4ea7\u54c1\u7ecf\u7406") || lower.contains("\u4ea7\u54c1\u8bbe\u8ba1") || lower.contains("\u9700\u6c42\u5206\u6790") || lower.contains("axure")
            || lower.contains("product manager") || lower.contains("product designer")) {
            return "PRODUCT";
        }
        if (lower.contains("\u7528\u6237\u8fd0\u8425") || lower.contains("\u5185\u5bb9\u8fd0\u8425") || lower.contains("\u6d3b\u52a8\u8fd0\u8425") || lower.contains("\u589e\u957f\u8fd0\u8425")
            || lower.contains("\u65b0\u5a92\u4f53") || lower.contains("\u8fd0\u8425\u4e13\u5458") || lower.contains("\u8fd0\u8425\u7ecf\u7406")) {
            return "OPERATION";
        }
        if (lower.contains("\u6570\u636e\u5206\u6790") || lower.contains("\u6570\u636e\u6316\u6398") || lower.contains("\u6570\u636e\u4ed3\u5e93") || lower.contains("bi")
            || lower.contains("data analyst") || lower.contains("data engineer") || lower.contains("tableau")) {
            return "DATA";
        }
        return "GENERAL";
    }

    private int estimateWaitSeconds(String status) {
        return STATUS_SUCCESS.equals(status) ? 0 : ESTIMATED_WAIT_SECONDS;
    }

    private String generateTaskNo() {
        String datePart = LocalDate.now().format(DateTimeFormatter.BASIC_ISO_DATE);
        String redisKey = "diag:taskno:" + datePart;
        long sequence = -1;
        try {
            Long value = stringRedisTemplate.opsForValue().increment(redisKey);
            if (value != null) {
                sequence = value;
                if (value == 1L) {
                    stringRedisTemplate.expire(redisKey, Duration.ofDays(2));
                }
            }
        } catch (Exception ex) {
            log.warn("redis unavailable, fallback to local task sequence: {}", ex.getMessage());
        }

        if (sequence < 0) {
            synchronized (LOCAL_TASK_NO_LOCK) {
                if (!Objects.equals(localTaskNoDate, datePart)) {
                    localTaskNoDate = datePart;
                    localTaskNoSeq = 0;
                }
                localTaskNoSeq++;
                sequence = localTaskNoSeq;
            }
        }
        return "DG" + datePart + String.format("%04d", sequence);
    }

    private String buildRequestHash(Long userId, Long jobId, String jdText, String resumeText, String clientRequestId) {
        String normalized = userId + "|"
            + (jobId == null ? "" : jobId) + "|"
            + normalizeText(jdText) + "|"
            + normalizeText(resumeText) + "|"
            + normalizeText(clientRequestId);
        return sha256Hex(normalized);
    }

    private String buildRetryHash(String oldRequestHash) {
        return sha256Hex(oldRequestHash + "|RETRY|" + System.nanoTime());
    }

    private String normalizeText(String text) {
        return text == null ? "" : text.trim();
    }

    private String sha256Hex(String value) {
        try {
            MessageDigest messageDigest = MessageDigest.getInstance("SHA-256");
            byte[] digest = messageDigest.digest(value.getBytes(StandardCharsets.UTF_8));
            StringBuilder sb = new StringBuilder();
            for (byte b : digest) {
                sb.append(String.format("%02x", b));
            }
            return sb.toString();
        } catch (NoSuchAlgorithmException ex) {
            throw new IllegalStateException("SHA-256 is unavailable", ex);
        }
    }

    private void recordMetricEvent(String eventType, Long userId, Long taskId, Object payload) {
        MetricEventEntity eventEntity = new MetricEventEntity();
        eventEntity.setEventType(eventType);
        eventEntity.setUserId(userId);
        eventEntity.setTaskId(taskId);
        eventEntity.setEventPayload(toJson(payload));
        eventEntity.setEventTime(LocalDateTime.now());
        metricEventMapper.insert(eventEntity);
    }

    private String toJson(Object value) {
        try {
            return objectMapper.writeValueAsString(value);
        } catch (JsonProcessingException ex) {
            throw new IllegalStateException("JSON serialization failed", ex);
        }
    }

    private Object parseJsonOrDefault(String json, Object defaultValue) {
        if (!StringUtils.hasText(json)) {
            return defaultValue;
        }
        try {
            return objectMapper.readValue(json, Object.class);
        } catch (JsonProcessingException ex) {
            return defaultValue;
        }
    }

    private BigDecimal defaultDecimal(BigDecimal value) {
        return value == null ? BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP) : value;
    }

    private Map<String, Double> defaultDynamicWeights() {
        Map<String, Double> weights = new LinkedHashMap<>();
        weights.put("skill", 0.45);
        weights.put("experience", 0.25);
        weights.put("education", 0.15);
        weights.put("project", 0.15);
        return weights;
    }

    private String truncateErrorMessage(String message) {
        String safeMessage = StringUtils.hasText(message) ? message : "Diagnosis task execution failed";
        return safeMessage.length() > 500 ? safeMessage.substring(0, 500) : safeMessage;
    }

    private Long resolveReportId(Long taskId, String status) {
        if (!STATUS_SUCCESS.equals(status)) {
            return null;
        }
        DiagnosisReportEntity report = diagnosisReportMapper.selectOne(
            Wrappers.<DiagnosisReportEntity>lambdaQuery()
                .eq(DiagnosisReportEntity::getTaskId, taskId)
                .select(DiagnosisReportEntity::getId, DiagnosisReportEntity::getTaskId)
                .last("LIMIT 1")
        );
        return report == null ? null : report.getId();
    }

    private TaskStatusData loadTaskStatusFromCache(String taskNo, Long userId) {
        try {
            String value = stringRedisTemplate.opsForValue().get(buildTaskStatusKey(taskNo));
            if (!StringUtils.hasText(value)) {
                return null;
            }
            TaskStatusCache cache = objectMapper.readValue(value, TaskStatusCache.class);
            if (!Objects.equals(cache.userId(), userId)) {
                throw new BusinessException("A0404", "Task not found");
            }
            return new TaskStatusData(
                cache.taskNo(),
                cache.status(),
                cache.currentStage(),
                cache.progressPercent(),
                cache.reportId(),
                cache.errorCode(),
                cache.errorMessage()
            );
        } catch (BusinessException ex) {
            throw ex;
        } catch (Exception ex) {
            return null;
        }
    }

    private void cacheTaskStatus(TaskStatusData data, Long userId) {
        try {
            TaskStatusCache cache = new TaskStatusCache(
                data.taskNo(),
                userId,
                data.status(),
                data.currentStage(),
                data.progressPercent(),
                data.reportId(),
                data.errorCode(),
                data.errorMessage()
            );
            stringRedisTemplate.opsForValue().set(buildTaskStatusKey(data.taskNo()), objectMapper.writeValueAsString(cache), TASK_STATUS_CACHE_TTL);
        } catch (Exception ex) {
            log.warn("failed to write diagnosis task cache, taskNo={}, message={}", data.taskNo(), ex.getMessage());
        }
    }

    private ActionPlanItemData toActionPlanItemData(ActionPlanItemEntity item) {
        return new ActionPlanItemData(
            item.getId(),
            item.getDayNo(),
            item.getPriorityLevel(),
            item.getTaskTitle(),
            item.getTaskDetail(),
            item.getEstimatedMinutes(),
            item.getEvidenceRef(),
            item.getAcceptanceCriteria(),
            item.getStatus(),
            item.getSortOrder()
        );
    }

    private String buildTaskStatusKey(String taskNo) {
        return "diag:task:" + taskNo;
    }

    private String buildTaskLockKey(String taskNo) {
        return "diag:lock:" + taskNo;
    }

    private record TaskStatusCache(
        String taskNo,
        Long userId,
        String status,
        String currentStage,
        Integer progressPercent,
        Long reportId,
        String errorCode,
        String errorMessage
    ) {
    }
}

