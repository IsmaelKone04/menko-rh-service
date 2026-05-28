package com.menko.rh.application.usecase;

import com.menko.rh.domain.exception.AuthenticationFailedException;
import com.menko.rh.domain.exception.MfaException;
import com.menko.rh.domain.exception.UserNotFoundException;
import com.menko.rh.domain.model.MfaSettings;
import com.menko.rh.domain.model.User;
import com.menko.rh.domain.port.in.MfaUseCase;
import com.menko.rh.domain.port.out.MfaSettingsRepositoryPort;
import com.menko.rh.domain.port.out.PasswordEncoderPort;
import com.menko.rh.domain.port.out.UserRepositoryPort;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.security.SecureRandom;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class MfaUseCaseImpl implements MfaUseCase {

    private final MfaSettingsRepositoryPort mfaSettingsRepository;
    private final UserRepositoryPort userRepository;
    private final PasswordEncoderPort passwordEncoder;

    @Value("${app.name:MenkoRH}")
    private String appName;

    private final SecureRandom secureRandom = new SecureRandom();

    @Override
    @Transactional
    public MfaSetupResult initSetup(UUID userId) {
        userRepository.findById(userId)
                .orElseThrow(() -> new UserNotFoundException(userId.toString()));

        // Génération d'un secret TOTP (base32 encodé, 20 bytes = 160 bits)
        byte[] secretBytes = new byte[20];
        secureRandom.nextBytes(secretBytes);
        String secret = encodeBase32(secretBytes);

        // Génération de codes de secours
        List<String> backupCodes = generateBackupCodes();

        String qrCodeUrl = "otpauth://totp/" + appName + "?secret=" + secret + "&issuer=" + appName;

        return new MfaSetupResult(secret, qrCodeUrl, backupCodes);
    }

    @Override
    @Transactional
    public void confirmSetup(UUID userId, String totpCode) {
        // Infrastructure TOTP-ready : validation du code à implémenter avec une lib TOTP
        // Pour Phase 1, on persiste juste la configuration
        MfaSettings settings = mfaSettingsRepository.findByUserId(userId)
                .orElse(MfaSettings.builder()
                        .id(UUID.randomUUID())
                        .userId(userId)
                        .enabled(false)
                        .createdAt(LocalDateTime.now())
                        .build());

        if (settings.isEnabled()) {
            throw new MfaException("MFA déjà activé pour cet utilisateur");
        }

        settings.enable("PENDING_SECRET", List.of());
        mfaSettingsRepository.save(settings);
    }

    @Override
    @Transactional
    public void disable(UUID userId, String password) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new UserNotFoundException(userId.toString()));

        if (!passwordEncoder.matches(password, user.getPasswordHash())) {
            throw new AuthenticationFailedException();
        }

        mfaSettingsRepository.findByUserId(userId).ifPresent(settings -> {
            settings.disable();
            mfaSettingsRepository.save(settings);
        });
    }

    @Override
    public MfaSettings getSettings(UUID userId) {
        return mfaSettingsRepository.findByUserId(userId)
                .orElse(MfaSettings.builder()
                        .userId(userId)
                        .enabled(false)
                        .createdAt(LocalDateTime.now())
                        .build());
    }

    private List<String> generateBackupCodes() {
        List<String> codes = new ArrayList<>();
        for (int i = 0; i < 8; i++) {
            byte[] codeBytes = new byte[5];
            secureRandom.nextBytes(codeBytes);
            StringBuilder code = new StringBuilder();
            for (byte b : codeBytes) {
                code.append(String.format("%02d", Math.abs(b) % 100));
            }
            codes.add(code.substring(0, 8));
        }
        return codes;
    }

    private String encodeBase32(byte[] bytes) {
        final String BASE32_CHARS = "ABCDEFGHIJKLMNOPQRSTUVWXYZ234567";
        StringBuilder result = new StringBuilder();
        int buffer = 0, bitsLeft = 0;
        for (byte b : bytes) {
            buffer = (buffer << 8) | (b & 0xFF);
            bitsLeft += 8;
            while (bitsLeft >= 5) {
                result.append(BASE32_CHARS.charAt((buffer >> (bitsLeft - 5)) & 31));
                bitsLeft -= 5;
            }
        }
        if (bitsLeft > 0) {
            result.append(BASE32_CHARS.charAt((buffer << (5 - bitsLeft)) & 31));
        }
        return result.toString();
    }
}
