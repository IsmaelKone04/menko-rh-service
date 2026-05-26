package com.menko.rh.domain.port.in;

import com.menko.rh.domain.model.RefreshToken;
import com.menko.rh.domain.model.User;

public interface AuthUseCase {

    record LoginCommand(String email, String password, String ipAddress, String userAgent) {}

    record LoginResult(User user, String accessToken, String refreshToken, long expiresIn) {}

    record RefreshCommand(String rawRefreshToken, String ipAddress, String userAgent) {}

    LoginResult login(LoginCommand command);

    LoginResult refresh(RefreshCommand command);

    void logout(String rawRefreshToken);

    void logoutAll(java.util.UUID userId);
}
