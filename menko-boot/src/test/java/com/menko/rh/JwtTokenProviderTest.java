package com.menko.rh;

import com.menko.rh.domain.model.User;
import com.menko.rh.domain.model.UserRole;
import com.menko.rh.domain.model.Role;
import com.menko.rh.domain.model.Permission;
import com.menko.rh.domain.port.out.UserRoleRepositoryPort;
import com.menko.rh.infrastructure.security.jwt.JwtTokenProvider;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Set;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@DisplayName("Tests du JwtTokenProvider")
class JwtTokenProviderTest {

    @Mock
    private UserRoleRepositoryPort userRoleRepository;

    private JwtTokenProvider jwtTokenProvider;

    private static final String SECRET = "menko-rh-test-jwt-secret-key-must-be-at-least-256-bits-long";
    private static final long EXPIRY_MS = 900_000L;

    @BeforeEach
    void setUp() {
        jwtTokenProvider = new JwtTokenProvider(userRoleRepository);
        ReflectionTestUtils.setField(jwtTokenProvider, "jwtSecret", SECRET);
        ReflectionTestUtils.setField(jwtTokenProvider, "accessExpiryMs", EXPIRY_MS);
    }

    @Test
    @DisplayName("Génère un access token valide")
    void generateAccessToken_isValid() {
        User user = buildUser();
        setupMockRoles(user.getId());

        String token = jwtTokenProvider.generateAccessToken(user);

        assertThat(token).isNotBlank();
        assertThat(jwtTokenProvider.validateAccessToken(token)).isTrue();
    }

    @Test
    @DisplayName("Extrait correctement le userId du token")
    void extractUserId_fromValidToken() {
        User user = buildUser();
        setupMockRoles(user.getId());

        String token = jwtTokenProvider.generateAccessToken(user);
        UUID extractedId = jwtTokenProvider.extractUserIdFromAccessToken(token);

        assertThat(extractedId).isEqualTo(user.getId());
    }

    @Test
    @DisplayName("Rejette un token avec une signature invalide")
    void validateToken_withInvalidSignature_returnsFalse() {
        assertThat(jwtTokenProvider.validateAccessToken("invalid.token.here")).isFalse();
    }

    @Test
    @DisplayName("Rejette un token null ou vide")
    void validateToken_withNullOrEmpty_returnsFalse() {
        assertThat(jwtTokenProvider.validateAccessToken(null)).isFalse();
        assertThat(jwtTokenProvider.validateAccessToken("")).isFalse();
    }

    @Test
    @DisplayName("Génère un refresh token raw non nul et unique")
    void generateRawRefreshToken_isUnique() {
        String token1 = jwtTokenProvider.generateRawRefreshToken();
        String token2 = jwtTokenProvider.generateRawRefreshToken();

        assertThat(token1).isNotBlank();
        assertThat(token2).isNotBlank();
        assertThat(token1).isNotEqualTo(token2);
    }

    @Test
    @DisplayName("Hash SHA-256 est déterministe")
    void hashToken_isDeterministic() {
        String raw = "test-token-value";
        String hash1 = jwtTokenProvider.hashToken(raw);
        String hash2 = jwtTokenProvider.hashToken(raw);

        assertThat(hash1).isEqualTo(hash2);
        assertThat(hash1).isNotEqualTo(raw);
    }

    @Test
    @DisplayName("Hash SHA-256 est différent pour des tokens différents")
    void hashToken_isDifferentForDifferentInputs() {
        String hash1 = jwtTokenProvider.hashToken("token-a");
        String hash2 = jwtTokenProvider.hashToken("token-b");

        assertThat(hash1).isNotEqualTo(hash2);
    }

    private User buildUser() {
        return User.builder()
                .id(UUID.randomUUID())
                .email("test@menko-rh.com")
                .firstName("Test")
                .lastName("User")
                .passwordHash("hash")
                .filialeId(UUID.randomUUID())
                .active(true)
                .createdAt(LocalDateTime.now())
                .build();
    }

    private void setupMockRoles(UUID userId) {
        Permission perm = Permission.builder()
                .id(UUID.randomUUID())
                .code("EMPLOYEE_READ")
                .module("PERSONNEL")
                .build();
        Role role = Role.builder()
                .id(UUID.randomUUID())
                .nom("ADMIN_RH")
                .permissions(Set.of(perm))
                .build();
        UserRole userRole = UserRole.builder()
                .id(UUID.randomUUID())
                .userId(userId)
                .roleId(role.getId())
                .role(role)
                .build();
        when(userRoleRepository.findByUserId(userId)).thenReturn(List.of(userRole));
    }
}
