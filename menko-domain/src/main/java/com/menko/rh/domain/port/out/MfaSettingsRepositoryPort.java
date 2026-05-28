package com.menko.rh.domain.port.out;

import com.menko.rh.domain.model.MfaSettings;

import java.util.Optional;
import java.util.UUID;

public interface MfaSettingsRepositoryPort {

    MfaSettings save(MfaSettings settings);

    Optional<MfaSettings> findByUserId(UUID userId);
}
