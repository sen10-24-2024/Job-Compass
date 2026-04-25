package com.vibecoding.jobcompass.modules.compliance.service;

public interface ComplianceService {

    DisplayModeData getDisplayMode();

    DisplayModeData updateDisplayMode(Long operatorUserId, UpdateDisplayModeCommand command);

    record DisplayModeData(
        String mode,
        boolean allowSourceJump
    ) {
    }

    record UpdateDisplayModeCommand(
        String mode,
        boolean allowSourceJump
    ) {
    }
}
