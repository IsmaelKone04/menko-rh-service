package com.menko.rh.domain.port.out;

import com.menko.rh.domain.model.User;

import java.util.UUID;

public interface TokenGeneratorPort {

    String generateAccessToken(User user);

    String generateRawRefreshToken();

    String hashToken(String rawToken);

    UUID extractUserIdFromAccessToken(String accessToken);

    boolean validateAccessToken(String accessToken);
}
