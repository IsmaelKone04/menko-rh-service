package com.menko.rh.application.usecase;

import com.menko.rh.domain.exception.AuthenticationFailedException;
import com.menko.rh.domain.exception.InvalidPasswordResetTokenException;
import com.menko.rh.domain.exception.UserNotFoundException;
import com.menko.rh.domain.model.PasswordResetToken;
import com.menko.rh.domain.model.User;
import com.menko.rh.domain.port.in.PasswordResetUseCase;
import com.menko.rh.domain.port.out.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.security.SecureRandom;
import java.time.LocalDateTime;
import java.util.Base64;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class PasswordResetUseCaseImpl implements PasswordResetUseCase {

    private final UserRepositoryPort userRepository;
    private final PasswordResetTokenRepositoryPort resetTokenRepository;
    private final PasswordEncoderPort passwordEncoder;
    private final TokenGeneratorPort tokenGenerator;
    private final NotificationPort notificationPort;

    @Value("${app.frontend-url:http://localhost:3000}")
    private String frontendUrl;

    @Value("${app.security.password-reset-expiry-minutes:60}")
    private int resetExpiryMinutes;

    private final SecureRandom secureRandom = new SecureRandom();

    @Override
    @Transactional
    public void requestPasswordReset(String email) {
        userRepository.findByEmail(email.toLowerCase()).ifPresent(user -> {
            resetTokenRepository.invalidateAllByUserId(user.getId());

            byte[] tokenBytes = new byte[48];
            secureRandom.nextBytes(tokenBytes);
            String rawToken = Base64.getUrlEncoder().withoutPadding().encodeToString(tokenBytes);
            String tokenHash = tokenGenerator.hashToken(rawToken);

            PasswordResetToken resetToken = PasswordResetToken.builder()
                    .id(UUID.randomUUID())
                    .tokenHash(tokenHash)
                    .userId(user.getId())
                    .expiresAt(LocalDateTime.now().plusMinutes(resetExpiryMinutes))
                    .used(false)
                    .createdAt(LocalDateTime.now())
                    .build();

            resetTokenRepository.save(resetToken);

            String resetLink = frontendUrl + "/reset-password?token=" + rawToken;
            notificationPort.sendPasswordResetEmail(user.getEmail(), user.getFullName(), resetLink);
            log.info("Password reset email sent to user={}", user.getEmail());
        });
        // Réponse identique qu'un email existe ou non (sécurité anti-énumération)
    }

    @Override
    @Transactional
    public void resetPassword(String rawToken, String newPassword) {
        String tokenHash = tokenGenerator.hashToken(rawToken);
        PasswordResetToken resetToken = resetTokenRepository.findByTokenHash(tokenHash)
                .orElseThrow(InvalidPasswordResetTokenException::new);

        if (!resetToken.isValid()) {
            throw new InvalidPasswordResetTokenException();
        }

        User user = userRepository.findById(resetToken.getUserId())
                .orElseThrow(() -> new UserNotFoundException(resetToken.getUserId().toString()));

        user.changePassword(passwordEncoder.encode(newPassword));
        userRepository.save(user);

        resetToken.markUsed();
        resetTokenRepository.save(resetToken);

        log.info("Password reset completed for user={}", user.getEmail());
    }

    @Override
    @Transactional
    public void changeOwnPassword(UUID userId, String currentPassword, String newPassword) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new UserNotFoundException(userId.toString()));

        if (!passwordEncoder.matches(currentPassword, user.getPasswordHash())) {
            throw new AuthenticationFailedException();
        }

        user.changePassword(passwordEncoder.encode(newPassword));
        userRepository.save(user);
    }

    @Override
    @Transactional
    public void adminResetPassword(UUID targetUserId, UUID actorId) {
        User user = userRepository.findById(targetUserId)
                .orElseThrow(() -> new UserNotFoundException(targetUserId.toString()));

        byte[] pwdBytes = new byte[12];
        secureRandom.nextBytes(pwdBytes);
        String tempPassword = Base64.getUrlEncoder().withoutPadding().encodeToString(pwdBytes);

        user.changePassword(passwordEncoder.encode(tempPassword));
        userRepository.save(user);

        notificationPort.sendWelcomeEmail(user.getEmail(), user.getFullName(), tempPassword);
        log.info("Admin password reset for user={} by actor={}", user.getEmail(), actorId);
    }
}
