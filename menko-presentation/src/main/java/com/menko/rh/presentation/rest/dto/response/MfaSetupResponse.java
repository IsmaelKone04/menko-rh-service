package com.menko.rh.presentation.rest.dto.response;

import lombok.Builder;
import lombok.Getter;

import java.util.List;

@Getter
@Builder
public class MfaSetupResponse {
    private final String secret;
    private final String qrCodeUrl;
    private final List<String> backupCodes;
}
