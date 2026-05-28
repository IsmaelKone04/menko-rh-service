package com.menko.rh.domain.port.in;

public interface PasswordResetUseCase {

    void requestPasswordReset(String email);

    void resetPassword(String rawToken, String newPassword);

    void changeOwnPassword(java.util.UUID userId, String currentPassword, String newPassword);

    void adminResetPassword(java.util.UUID targetUserId, java.util.UUID actorId);
}
