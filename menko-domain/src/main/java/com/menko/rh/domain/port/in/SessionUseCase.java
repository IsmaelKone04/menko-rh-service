package com.menko.rh.domain.port.in;

import com.menko.rh.domain.model.LoginHistory;
import com.menko.rh.domain.model.RefreshToken;

import java.util.List;
import java.util.UUID;

public interface SessionUseCase {

    List<RefreshToken> getActiveSessions(UUID userId);

    void revokeSession(UUID sessionId, UUID requestingUserId);

    List<LoginHistory> getLoginHistory(UUID userId, int page, int size);
}
