package com.vibecoding.jobcompass.modules.feedback.controller;

import com.vibecoding.jobcompass.common.api.ApiResponse;
import com.vibecoding.jobcompass.common.security.SecurityUtils;
import com.vibecoding.jobcompass.modules.feedback.service.FeedbackService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/feedback")
public class FeedbackController {

    private final FeedbackService feedbackService;

    public FeedbackController(FeedbackService feedbackService) {
        this.feedbackService = feedbackService;
    }

    @PostMapping("/interview")
    public ApiResponse<FeedbackService.FeedbackResult> submitInterviewFeedback(
        @Valid @RequestBody InterviewFeedbackRequest request
    ) {
        Long userId = SecurityUtils.getCurrentUserIdOrThrow();
        return ApiResponse.success(
            feedbackService.submitInterviewFeedback(
                userId,
                new FeedbackService.SubmitFeedbackCommand(
                    request.reportId(),
                    request.beforeInviteCount(),
                    request.afterInviteCount(),
                    request.feedbackNote()
                )
            )
        );
    }

    public record InterviewFeedbackRequest(
        Long reportId,
        @NotNull(message = "beforeInviteCount不能为空")
        @Min(value = 0, message = "beforeInviteCount不能为负数")
        Integer beforeInviteCount,
        @NotNull(message = "afterInviteCount不能为空")
        @Min(value = 0, message = "afterInviteCount不能为负数")
        Integer afterInviteCount,
        String feedbackNote
    ) {
    }
}
