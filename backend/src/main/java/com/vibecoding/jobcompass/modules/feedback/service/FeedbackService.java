package com.vibecoding.jobcompass.modules.feedback.service;

public interface FeedbackService {

    FeedbackResult submitInterviewFeedback(Long userId, SubmitFeedbackCommand command);

    record SubmitFeedbackCommand(
        Long reportId,
        Integer beforeInviteCount,
        Integer afterInviteCount,
        String feedbackNote
    ) {
    }

    record FeedbackResult(
        Long feedbackId,
        Long reportId
    ) {
    }
}
