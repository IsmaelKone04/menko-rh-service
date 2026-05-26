package com.menko.rh.domain.port.out;

public interface NotificationPort {

    void sendPasswordResetEmail(String toEmail, String fullName, String resetLink);

    void sendWelcomeEmail(String toEmail, String fullName, String temporaryPassword);

    void sendAccountLockedEmail(String toEmail, String fullName, java.time.LocalDateTime lockedUntil);
}
