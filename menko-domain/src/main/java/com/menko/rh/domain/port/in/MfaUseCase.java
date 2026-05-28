package com.menko.rh.domain.port.in;

import com.menko.rh.domain.model.MfaSettings;

import java.util.UUID;

public interface MfaUseCase {

    record MfaSetupResult(String secret, String qrCodeUrl, java.util.List<String> backupCodes) {}

    MfaSetupResult initSetup(UUID userId);

    void confirmSetup(UUID userId, String totpCode);

    void disable(UUID userId, String password);

    MfaSettings getSettings(UUID userId);
}
