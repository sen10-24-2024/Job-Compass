package com.vibecoding.jobcompass.modules.feedback.service.impl;

import com.vibecoding.jobcompass.common.exception.BusinessException;
import com.vibecoding.jobcompass.modules.audit.service.AuditLogService;
import com.vibecoding.jobcompass.modules.diagnosis.entity.DiagnosisReportEntity;
import com.vibecoding.jobcompass.modules.diagnosis.mapper.DiagnosisReportMapper;
import com.vibecoding.jobcompass.modules.feedback.entity.InterviewFeedbackEntity;
import com.vibecoding.jobcompass.modules.feedback.mapper.InterviewFeedbackMapper;
import com.vibecoding.jobcompass.modules.feedback.service.FeedbackService;
import com.vibecoding.jobcompass.modules.metrics.entity.MetricEventEntity;
import com.vibecoding.jobcompass.modules.metrics.mapper.MetricEventMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Service
public class FeedbackServiceImpl implements FeedbackService {

    private static final Logger log = LoggerFactory.getLogger(FeedbackServiceImpl.class);

    private final InterviewFeedbackMapper interviewFeedbackMapper;
    private final DiagnosisReportMapper diagnosisReportMapper;
    private final MetricEventMapper metricEventMapper;
    private final AuditLogService auditLogService;

    public FeedbackServiceImpl(
        InterviewFeedbackMapper interviewFeedbackMapper,
        DiagnosisReportMapper diagnosisReportMapper,
        MetricEventMapper metricEventMapper,
        AuditLogService auditLogService
    ) {
        this.interviewFeedbackMapper = interviewFeedbackMapper;
        this.diagnosisReportMapper = diagnosisReportMapper;
        this.metricEventMapper = metricEventMapper;
        this.auditLogService = auditLogService;
    }

    @Override
    @Transactional
    public FeedbackResult submitInterviewFeedback(Long userId, SubmitFeedbackCommand command) {
        DiagnosisReportEntity reportEntity = null;
        if (command.reportId() != null) {
            reportEntity = diagnosisReportMapper.selectById(command.reportId());
            if (reportEntity == null || !userId.equals(reportEntity.getUserId())) {
                throw new BusinessException("A0404", "报告不存在");
            }
        }

        InterviewFeedbackEntity feedbackEntity = new InterviewFeedbackEntity();
        feedbackEntity.setUserId(userId);
        feedbackEntity.setReportId(command.reportId());
        feedbackEntity.setBeforeInviteCount(command.beforeInviteCount());
        feedbackEntity.setAfterInviteCount(command.afterInviteCount());
        feedbackEntity.setFeedbackNote(command.feedbackNote());
        feedbackEntity.setSubmittedAt(LocalDateTime.now());
        interviewFeedbackMapper.insert(feedbackEntity);

        MetricEventEntity metricEvent = new MetricEventEntity();
        metricEvent.setEventType("QUESTIONNAIRE_SUBMITTED");
        metricEvent.setUserId(userId);
        metricEvent.setTaskId(reportEntity == null ? null : reportEntity.getTaskId());
        metricEvent.setEventPayload("{\"source\":\"feedback\"}");
        metricEvent.setEventTime(LocalDateTime.now());
        metricEventMapper.insert(metricEvent);

        auditLogService.record(
            "SUBMIT_FEEDBACK",
            "REPORT",
            command.reportId() == null ? null : String.valueOf(command.reportId()),
            "0",
            command
        );
        log.info("操作:{} 用户:{} 结果:{}", "SUBMIT_FEEDBACK", userId, "SUCCESS");
        return new FeedbackResult(feedbackEntity.getId(), command.reportId());
    }
}
