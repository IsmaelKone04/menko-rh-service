-- ============================================================
-- MENKO RH — Migration V1 : Schéma initial Phase 1
-- ============================================================

CREATE EXTENSION IF NOT EXISTS "pgcrypto";

-- FILIALES
CREATE TABLE filiales (
    id          UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    code        VARCHAR(10) UNIQUE NOT NULL,
    nom         VARCHAR(100) NOT NULL,
    description TEXT,
    active      BOOLEAN NOT NULL DEFAULT TRUE,
    created_at  TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    updated_at  TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

-- FILIALE_CONFIGS
CREATE TABLE filiale_configs (
    id                    UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    filiale_id            UUID NOT NULL UNIQUE REFERENCES filiales(id) ON DELETE CASCADE,
    matricule_prefix      VARCHAR(10),
    matricule_format      VARCHAR(50) NOT NULL DEFAULT '{PREFIX}-{YEAR}-{SEQ:4}',
    max_leave_days        INT NOT NULL DEFAULT 30,
    lock_after_attempts   INT NOT NULL DEFAULT 5,
    auto_unlock_minutes   INT NOT NULL DEFAULT 30,
    timezone              VARCHAR(50) NOT NULL DEFAULT 'Africa/Abidjan',
    currency              VARCHAR(3) NOT NULL DEFAULT 'XOF',
    created_at            TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    updated_at            TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

-- ROLES
CREATE TABLE roles (
    id          UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    nom         VARCHAR(50) UNIQUE NOT NULL,
    description VARCHAR(255),
    created_at  TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

-- PERMISSIONS
CREATE TABLE permissions (
    id          UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    code        VARCHAR(100) UNIQUE NOT NULL,
    description VARCHAR(255),
    module      VARCHAR(50) NOT NULL,
    created_at  TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

-- ROLE_PERMISSIONS
CREATE TABLE role_permissions (
    role_id       UUID NOT NULL REFERENCES roles(id) ON DELETE CASCADE,
    permission_id UUID NOT NULL REFERENCES permissions(id) ON DELETE CASCADE,
    PRIMARY KEY (role_id, permission_id)
);

-- USERS
CREATE TABLE users (
    id                    UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    email                 VARCHAR(150) UNIQUE NOT NULL,
    password_hash         VARCHAR(255) NOT NULL,
    first_name            VARCHAR(100) NOT NULL,
    last_name             VARCHAR(100) NOT NULL,
    phone_number          VARCHAR(20),
    avatar_url            VARCHAR(500),
    preferred_locale      VARCHAR(10) NOT NULL DEFAULT 'fr',
    filiale_id            UUID REFERENCES filiales(id) ON DELETE SET NULL,
    active                BOOLEAN NOT NULL DEFAULT TRUE,
    email_verified        BOOLEAN NOT NULL DEFAULT FALSE,
    failed_attempts       INT NOT NULL DEFAULT 0,
    locked_until          TIMESTAMPTZ,
    last_login_at         TIMESTAMPTZ,
    password_changed_at   TIMESTAMPTZ,
    must_change_password  BOOLEAN NOT NULL DEFAULT FALSE,
    created_at            TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    updated_at            TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

-- USER_ROLES
CREATE TABLE user_roles (
    id          UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    user_id     UUID NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    role_id     UUID NOT NULL REFERENCES roles(id) ON DELETE CASCADE,
    filiale_id  UUID REFERENCES filiales(id) ON DELETE SET NULL,
    granted_by  UUID REFERENCES users(id) ON DELETE SET NULL,
    granted_at  TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    UNIQUE (user_id, role_id, filiale_id)
);

-- REFRESH_TOKENS
CREATE TABLE refresh_tokens (
    id           UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    token_hash   VARCHAR(255) UNIQUE NOT NULL,
    family_id    UUID NOT NULL,
    user_id      UUID NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    expires_at   TIMESTAMPTZ NOT NULL,
    revoked      BOOLEAN NOT NULL DEFAULT FALSE,
    revoked_at   TIMESTAMPTZ,
    replaced_by  UUID REFERENCES refresh_tokens(id),
    device_info  VARCHAR(255),
    ip_address   VARCHAR(45),
    created_at   TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

-- LOGIN_HISTORY
CREATE TABLE login_history (
    id               UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    user_id          UUID REFERENCES users(id) ON DELETE SET NULL,
    email_attempted  VARCHAR(150) NOT NULL,
    success          BOOLEAN NOT NULL,
    failure_reason   VARCHAR(100),
    ip_address       VARCHAR(45) NOT NULL,
    user_agent       VARCHAR(500),
    country_code     VARCHAR(3),
    city             VARCHAR(100),
    created_at       TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

-- MFA_SETTINGS
CREATE TABLE mfa_settings (
    id           UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    user_id      UUID NOT NULL UNIQUE REFERENCES users(id) ON DELETE CASCADE,
    totp_secret  VARCHAR(255),
    enabled      BOOLEAN NOT NULL DEFAULT FALSE,
    backup_codes JSONB,
    enrolled_at  TIMESTAMPTZ,
    created_at   TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    updated_at   TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

-- PASSWORD_RESET_TOKENS
CREATE TABLE password_reset_tokens (
    id          UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    token_hash  VARCHAR(255) UNIQUE NOT NULL,
    user_id     UUID NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    expires_at  TIMESTAMPTZ NOT NULL,
    used        BOOLEAN NOT NULL DEFAULT FALSE,
    used_at     TIMESTAMPTZ,
    created_at  TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

-- AUDIT_LOGS
CREATE TABLE audit_logs (
    id            UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    actor_id      UUID,
    actor_email   VARCHAR(150),
    action        VARCHAR(100) NOT NULL,
    entity_type   VARCHAR(50),
    entity_id     UUID,
    old_value     JSONB,
    new_value     JSONB,
    ip_address    VARCHAR(45),
    user_agent    VARCHAR(500),
    filiale_id    UUID,
    success       BOOLEAN NOT NULL,
    error_message TEXT,
    created_at    TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

-- ============================================================
-- INDEXES
-- ============================================================
CREATE INDEX idx_users_email         ON users(email);
CREATE INDEX idx_users_filiale       ON users(filiale_id);
CREATE INDEX idx_users_active        ON users(active);

CREATE INDEX idx_user_roles_user     ON user_roles(user_id);
CREATE INDEX idx_user_roles_role     ON user_roles(role_id);
CREATE INDEX idx_user_roles_filiale  ON user_roles(filiale_id);

CREATE INDEX idx_refresh_tokens_hash   ON refresh_tokens(token_hash);
CREATE INDEX idx_refresh_tokens_user   ON refresh_tokens(user_id);
CREATE INDEX idx_refresh_tokens_family ON refresh_tokens(family_id);

CREATE INDEX idx_login_history_user    ON login_history(user_id);
CREATE INDEX idx_login_history_created ON login_history(created_at DESC);

CREATE INDEX idx_audit_logs_actor      ON audit_logs(actor_id);
CREATE INDEX idx_audit_logs_entity     ON audit_logs(entity_type, entity_id);
CREATE INDEX idx_audit_logs_created    ON audit_logs(created_at DESC);
CREATE INDEX idx_audit_logs_filiale    ON audit_logs(filiale_id);

CREATE INDEX idx_password_reset_hash   ON password_reset_tokens(token_hash);
CREATE INDEX idx_password_reset_user   ON password_reset_tokens(user_id);
