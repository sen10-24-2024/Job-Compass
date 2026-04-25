package com.vibecoding.jobcompass.modules.compliance.controller;

import com.vibecoding.jobcompass.common.api.ApiResponse;
import com.vibecoding.jobcompass.common.security.SecurityUtils;
import com.vibecoding.jobcompass.modules.compliance.service.ComplianceService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/compliance")
public class ComplianceController {

    private final ComplianceService complianceService;

    public ComplianceController(ComplianceService complianceService) {
        this.complianceService = complianceService;
    }

    @GetMapping("/display-mode")
    public ApiResponse<ComplianceService.DisplayModeData> getDisplayMode() {
        return ApiResponse.success(complianceService.getDisplayMode());
    }

    @PutMapping("/display-mode")
    @PreAuthorize("hasRole('ADMIN')")
    public ApiResponse<ComplianceService.DisplayModeData> updateDisplayMode(@Valid @RequestBody UpdateDisplayModeRequest request) {
        Long userId = SecurityUtils.getCurrentUserIdOrThrow();
        return ApiResponse.success(
            complianceService.updateDisplayMode(
                userId,
                new ComplianceService.UpdateDisplayModeCommand(request.mode(), request.allowSourceJump())
            )
        );
    }

    public record UpdateDisplayModeRequest(
        @NotBlank(message = "mode不能为空")
        String mode,
        boolean allowSourceJump
    ) {
    }
}
