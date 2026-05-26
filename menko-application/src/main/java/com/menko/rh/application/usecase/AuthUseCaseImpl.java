package com.menko.rh.application.usecase;

import com.menko.rh.domain.exception.*;
import com.menko.rh.domain.model.*;
import com.menko.rh.domain.port.in.AuthUseCase;
import com.menko.rh.domain.port.out.*;
import com.menko.rh.domain.valueobject.TokenFamily;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class AuthUseCaseImpl implements AuthUseCase {

    private final UserRepositoryPort userRepository;
    private final RefreshTokenRepositoryPort refreshTokenRepository;
    private final LoginHistoryRepositoryPort loginHistoryRepository;
    private final AuditLogRepositoryPort auditLogRepository;
    private final PasswordEncoderPort passwordEncoder;
    private final TokenGeneratorPort tokenGenerator;
    private final FilialeRepositoryPort filialeRepository;

    @Value("${app.security.max-failed-attempts:5}")
    private int maxFailedAttempts;

    @Value("${app.security.lock-duration-minutes:30}")
    private int lockDurationMinutes;

    @Value("${app.jwt.refresh-expiry-days:7}")
    private int refreshExpiryDays;

    @Value("${app.jwt.access-expiry-ms:900000}")
    private long accessExpiryMs;

    @Override
    @Transactional
    public LoginResult login(LoginCommand command) {
        User user = userRepository.findByEmail(command.email().toLowerCase())
                .orElse(null);

        if (user == null || !passwordEncoder.matches(command.password(), user.getPasswordHash())) {
            recordFailedLogin(user, command.email(), "WRONG_PASSWORD", command.ipAddress(), command.userAgent());
            if (user != null) {
                handleFailedAttempt(user);
            }
            throw new AuthenticationFailedException();
        }

        if (!user.isActive()) {
            recordFailedLogin(user, command.email(), "ACCOUNT_INACTIVE", command.ipAddress(), command.userAgent());
            throw new AccountInactiveException();
        }

        if (user.isLocked()) {
            recordFailedLogin(user, command.email(), "ACCOUNT_LOCKED", command.ipAddress(), command.userAgent());
            throw new AccountLockedException(user.getLockedUntil());
        }

        user.recordLogin();
        userRepository.save(user);

        String accessToken = tokenGenerator.generateAccessToken(user);
        String rawRefreshToken = tokenGenerator.generateRawRefreshToken();
        String tokenHash = tokenGenerator.hashToken(rawRefreshToken);

        RefreshToken refreshToken = RefreshToken.builder()
                .id(UUID.randomUUID())
                .tokenHash(tokenHash)
                .familyId(TokenFamily.newFamily().value())
                .userId(user.getId())
                .expiresAt(LocalDateTime.now().plusDays(refreshExpiryDays))
                .revoked(false)
                .deviceInfo(command.userAgent())
                .ipAddress(command.ipAddress())
                .createdAt(LocalDateTime.now())
                .build();

        refreshTokenRepository.save(refreshToken);

        recordSuccessfulLogin(user, command.ipAddress(), command.userAgent());
        auditLog(user.getId(), user.getEmail(), "LOGIN", "USER", user.getId(), null, null,
                command.ipAddress(), command.userAgent(), user.getFilialeId(), true, null);

        log.info("Login successful for user={}", user.getEmail());
        return new LoginResult(user, accessToken, rawRefreshToken, accessExpiryMs / 1000);
    }

    @Override
    @Transactional
    public LoginResult refresh(RefreshCommand command) {
        String tokenHash = tokenGenerator.hashToken(command.rawRefreshToken());
        RefreshToken existingToken = refreshTokenRepository.findByTokenHash(tokenHash)
                .orElseThrow(TokenRevokedException::new);

        if (existingToken.isExpired()) {
            throw new TokenExpiredException();
        }

        if (existingToken.isRevoked()) {
            // Détection de vol : token révoqué réutilisé → invalider toute la famille
            log.warn("Reuse of revoked token detected for family={}", existingToken.getFamilyId());
            refreshTokenRepository.revokeAllByFamilyId(existingToken.getFamilyId());
            throw new TokenFamilyCompromisedException();
        }

        User user = userRepository.findById(existingToken.getUserId())
                .orElseThrow(() -> new UserNotFoundException(existingToken.getUserId().toString()));

        if (!user.isActive()) {
            throw new AccountInactiveException();
        }

        existingToken.revoke();
        refreshTokenRepository.save(existingToken);

        String newAccessToken = tokenGenerator.generateAccessToken(user);
        String newRawRefreshToken = tokenGenerator.generateRawRefreshToken();
        String newTokenHash = tokenGenerator.hashToken(newRawRefreshToken);

        RefreshToken newRefreshToken = RefreshToken.builder()
                .id(UUID.randomUUID())
                .tokenHash(newTokenHash)
                .familyId(existingToken.getFamilyId())
                .userId(user.getId())
                .expiresAt(LocalDateTime.now().plusDays(refreshExpiryDays))
                .revoked(false)
                .deviceInfo(command.userAgent())
                .ipAddress(command.ipAddress())
                .createdAt(LocalDateTime.now())
                .build();

        refreshTokenRepository.save(newRefreshToken);

        return new LoginResult(user, newAccessToken, newRawRefreshToken, accessExpiryMs / 1000);
    }

    @Override
    @Transactional
    public void logout(String rawRefreshToken) {
        String tokenHash = tokenGenerator.hashToken(rawRefreshToken);
        refreshTokenRepository.findByTokenHash(tokenHash).ifPresent(token -> {
            token.revoke();
            refreshTokenRepository.save(token);
        });
    }

    @Override
    @Transactional
    public void logoutAll(UUID userId) {
        refreshTokenRepository.revokeAllByUserId(userId);
        log.info("All sessions revoked for userId={}", userId);
    }

    private void handleFailedAttempt(User user) {
        int prevAttempts = user.getFailedAttempts();
        user.incrementFailedAttempts(maxFailedAttempts, lockDurationMinutes);
        userRepository.save(user);
        if (user.isLocked() && prevAttempts < maxFailedAttempts) {
            log.warn("Account locked for user={} until={}", user.getEmail(), user.getLockedUntil());
        }
    }

    private void recordFailedLogin(User user, String emailAttempted, String reason,
                                   String ip, String userAgent) {
        loginHistoryRepository.save(LoginHistory.builder()
                .id(UUID.randomUUID())
                .userId(user != null ? user.getId() : null)
                .emailAttempted(emailAttempted)
                .success(false)
                .failureReason(reason)
                .ipAddress(ip)
                .userAgent(userAgent)
                .createdAt(LocalDateTime.now())
                .build());
    }

    private void recordSuccessfulLogin(User user, String ip, String userAgent) {
        loginHistoryRepository.save(LoginHistory.builder()
                .id(UUID.randomUUID())
                .userId(user.getId())
                .emailAttempted(user.getEmail())
                .success(true)
                .ipAddress(ip)
                .userAgent(userAgent)
                .createdAt(LocalDateTime.now())
                .build());
    }

    private void auditLog(UUID actorId, String actorEmail, String action, String entityType,
                          UUID entityId, String oldValue, String newValue,
                          String ip, String userAgent, UUID filialeId, boolean success, String error) {
        auditLogRepository.save(AuditLog.builder()
                .id(UUID.randomUUID())
                .actorId(actorId)
                .actorEmail(actorEmail)
                .action(action)
                .entityType(entityType)
                .entityId(entityId)
                .oldValue(oldValue)
                .newValue(newValue)
                .ipAddress(ip)
                .userAgent(userAgent)
                .filialeId(filialeId)
                .success(success)
                .errorMessage(error)
                .createdAt(LocalDateTime.now())
                .build());
    }
}
