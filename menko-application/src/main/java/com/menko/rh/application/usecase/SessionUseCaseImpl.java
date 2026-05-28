package com.menko.rh.application.usecase;

import com.menko.rh.domain.exception.PermissionDeniedException;
import com.menko.rh.domain.exception.TokenRevokedException;
import com.menko.rh.domain.model.LoginHistory;
import com.menko.rh.domain.model.RefreshToken;
import com.menko.rh.domain.port.in.SessionUseCase;
import com.menko.rh.domain.port.out.LoginHistoryRepositoryPort;
import com.menko.rh.domain.port.out.RefreshTokenRepositoryPort;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class SessionUseCaseImpl implements SessionUseCase {

    private final RefreshTokenRepositoryPort refreshTokenRepository;
    private final LoginHistoryRepositoryPort loginHistoryRepository;

    @Override
    @Transactional(readOnly = true)
    public List<RefreshToken> getActiveSessions(UUID userId) {
        return refreshTokenRepository.findActiveByUserId(userId);
    }

    @Override
    @Transactional
    public void revokeSession(UUID sessionId, UUID requestingUserId) {
        List<RefreshToken> sessions = refreshTokenRepository.findActiveByUserId(requestingUserId);
        RefreshToken target = sessions.stream()
                .filter(s -> s.getId().equals(sessionId))
                .findFirst()
                .orElseThrow(TokenRevokedException::new);

        if (!target.getUserId().equals(requestingUserId)) {
            throw new PermissionDeniedException("session");
        }

        target.revoke();
        refreshTokenRepository.save(target);
    }

    @Override
    @Transactional(readOnly = true)
    public List<LoginHistory> getLoginHistory(UUID userId, int page, int size) {
        return loginHistoryRepository.findByUserId(userId, page, size);
    }
}
