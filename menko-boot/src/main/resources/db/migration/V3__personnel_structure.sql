-- ============================================================
-- MENKO RH — Migration V3 : Personnel & Structure organisationnelle
-- Phase 2
-- Tables : departments, positions, employee_number_sequences,
--           employees, emergency_contacts, bank_accounts, career_history
-- ============================================================

-- ============================================================
-- TYPES POSTGRESQL
-- ============================================================

CREATE TYPE contract_type AS ENUM (
    'CDI', 'CDD', 'STAGE', 'CONSULTANT', 'FREELANCE'
);

CREATE TYPE employment_status AS ENUM (
    'ACTIVE', 'PROBATION', 'SUSPENDED', 'ON_LEAVE',
    'RESIGNED', 'TERMINATED'
);

CREATE TYPE gender_type AS ENUM (
    'MALE', 'FEMALE', 'OTHER', 'PREFER_NOT_TO_SAY'
);

CREATE TYPE career_change_type AS ENUM (
    'HIRE', 'TRANSFER', 'PROMOTION', 'DEMOTION',
    'STATUS_CHANGE', 'CONTRACT_CHANGE', 'DEPARTMENT_CHANGE',
    'TERMINATION'
);

-- ============================================================
-- DEPARTMENTS
-- ============================================================

CREATE TABLE departments (
    id              UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    filiale_id      UUID NOT NULL REFERENCES filiales(id) ON DELETE RESTRICT,
    parent_id       UUID REFERENCES departments(id) ON DELETE SET NULL,
    manager_user_id UUID REFERENCES users(id) ON DELETE SET NULL,
    nom             VARCHAR(100) NOT NULL,
    code            VARCHAR(20) NOT NULL,
    description     TEXT,
    active          BOOLEAN NOT NULL DEFAULT TRUE,
    created_at      TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    updated_at      TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    created_by      UUID REFERENCES users(id),
    updated_by      UUID REFERENCES users(id),
    CONSTRAINT uq_department_code_filiale UNIQUE (filiale_id, code)
);

CREATE INDEX idx_departments_filiale ON departments(filiale_id);
CREATE INDEX idx_departments_parent  ON departments(parent_id);
CREATE INDEX idx_departments_manager ON departments(manager_user_id);
CREATE INDEX idx_departments_active  ON departments(filiale_id, active);

-- ============================================================
-- POSITIONS (Fiches de poste)
-- ============================================================

CREATE TABLE positions (
    id                      UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    filiale_id              UUID NOT NULL REFERENCES filiales(id) ON DELETE RESTRICT,
    department_id           UUID REFERENCES departments(id) ON DELETE SET NULL,
    title                   VARCHAR(150) NOT NULL,
    code                    VARCHAR(30) NOT NULL,
    description             TEXT,
    responsibilities        TEXT,
    required_qualifications TEXT,
    level                   INTEGER NOT NULL DEFAULT 1 CHECK (level BETWEEN 1 AND 10),
    min_salary              NUMERIC(15, 2),
    max_salary              NUMERIC(15, 2),
    active                  BOOLEAN NOT NULL DEFAULT TRUE,
    created_at              TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    updated_at              TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    created_by              UUID REFERENCES users(id),
    updated_by              UUID REFERENCES users(id),
    CONSTRAINT uq_position_code_filiale UNIQUE (filiale_id, code),
    CONSTRAINT chk_salary_range CHECK (
        min_salary IS NULL OR max_salary IS NULL OR min_salary <= max_salary
    )
);

CREATE INDEX idx_positions_filiale    ON positions(filiale_id);
CREATE INDEX idx_positions_department ON positions(department_id);
CREATE INDEX idx_positions_active     ON positions(filiale_id, active);
CREATE INDEX idx_positions_level      ON positions(level);

-- ============================================================
-- EMPLOYEE NUMBER SEQUENCES (compteur matricule par filiale)
-- Le format et prefix sont déjà dans filiale_configs.
-- Cette table stocke uniquement le compteur courant.
-- ============================================================

CREATE TABLE employee_number_sequences (
    filiale_id    UUID PRIMARY KEY REFERENCES filiales(id) ON DELETE CASCADE,
    current_value INTEGER NOT NULL DEFAULT 0
);

-- ============================================================
-- EMPLOYEES
-- ============================================================

CREATE TABLE employees (
    id                   UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    user_id              UUID UNIQUE REFERENCES users(id) ON DELETE SET NULL,
    filiale_id           UUID NOT NULL REFERENCES filiales(id) ON DELETE RESTRICT,
    department_id        UUID REFERENCES departments(id) ON DELETE SET NULL,
    position_id          UUID REFERENCES positions(id) ON DELETE SET NULL,
    manager_id           UUID REFERENCES employees(id) ON DELETE SET NULL,

    -- Identification
    employee_number      VARCHAR(50) NOT NULL,

    -- Informations personnelles
    first_name           VARCHAR(100) NOT NULL,
    last_name            VARCHAR(100) NOT NULL,
    date_of_birth        DATE,
    gender               gender_type,
    nationality          VARCHAR(100),
    national_id          VARCHAR(50),
    cnps_number          VARCHAR(50),

    -- Contact
    professional_email   VARCHAR(255),
    personal_email       VARCHAR(255),
    phone_primary        VARCHAR(20),
    phone_secondary      VARCHAR(20),
    address              TEXT,
    city                 VARCHAR(100),
    country              VARCHAR(100) NOT NULL DEFAULT 'Cameroun',

    -- Emploi
    hire_date            DATE NOT NULL,
    contract_type        contract_type NOT NULL,
    contract_start_date  DATE,
    contract_end_date    DATE,
    probation_end_date   DATE,
    employment_status    employment_status NOT NULL DEFAULT 'ACTIVE',
    termination_date     DATE,
    termination_reason   TEXT,

    -- Photo
    photo_url            VARCHAR(500),

    -- Audit
    created_at           TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    updated_at           TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    created_by           UUID REFERENCES users(id),
    updated_by           UUID REFERENCES users(id),

    CONSTRAINT uq_employee_number_filiale UNIQUE (filiale_id, employee_number),
    CONSTRAINT chk_cdd_end_date CHECK (
        contract_type != 'CDD' OR contract_end_date IS NOT NULL
    ),
    CONSTRAINT chk_termination_date CHECK (
        employment_status NOT IN ('RESIGNED', 'TERMINATED') OR termination_date IS NOT NULL
    )
);

-- Index scalaires
CREATE INDEX idx_employees_filiale       ON employees(filiale_id);
CREATE INDEX idx_employees_department    ON employees(department_id);
CREATE INDEX idx_employees_position      ON employees(position_id);
CREATE INDEX idx_employees_manager       ON employees(manager_id);
CREATE INDEX idx_employees_user          ON employees(user_id);
CREATE INDEX idx_employees_status        ON employees(filiale_id, employment_status);
CREATE INDEX idx_employees_contract_type ON employees(filiale_id, contract_type);
CREATE INDEX idx_employees_hire_date     ON employees(hire_date);
CREATE INDEX idx_employees_contract_end  ON employees(contract_end_date)
    WHERE contract_end_date IS NOT NULL;
CREATE INDEX idx_employees_name          ON employees(filiale_id, last_name, first_name);
CREATE INDEX idx_employees_number        ON employees(employee_number);

-- Index full-text (recherche française)
CREATE INDEX idx_employees_fts ON employees USING gin (
    to_tsvector('french',
        COALESCE(first_name, '') || ' ' ||
        COALESCE(last_name, '') || ' ' ||
        COALESCE(employee_number, '') || ' ' ||
        COALESCE(professional_email, '') || ' ' ||
        COALESCE(cnps_number, '') || ' ' ||
        COALESCE(national_id, '')
    )
);

-- ============================================================
-- EMERGENCY_CONTACTS
-- ============================================================

CREATE TABLE emergency_contacts (
    id           UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    employee_id  UUID NOT NULL REFERENCES employees(id) ON DELETE CASCADE,
    name         VARCHAR(200) NOT NULL,
    relationship VARCHAR(50) NOT NULL,
    phone_primary   VARCHAR(20) NOT NULL,
    phone_secondary VARCHAR(20),
    email        VARCHAR(255),
    is_primary   BOOLEAN NOT NULL DEFAULT FALSE,
    created_at   TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    updated_at   TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE INDEX idx_emergency_contacts_employee ON emergency_contacts(employee_id);
CREATE INDEX idx_emergency_contacts_primary  ON emergency_contacts(employee_id, is_primary);

-- ============================================================
-- BANK_ACCOUNTS (données sensibles chiffrées au niveau applicatif)
-- account_number_encrypted et iban_encrypted sont chiffrés
-- via AES-256-GCM par EncryptedStringConverter.java
-- ============================================================

CREATE TABLE bank_accounts (
    id                      UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    employee_id             UUID NOT NULL REFERENCES employees(id) ON DELETE CASCADE,
    bank_name               VARCHAR(100) NOT NULL,
    account_holder_name     VARCHAR(200) NOT NULL,
    account_number_encrypted TEXT NOT NULL,
    iban_encrypted          TEXT,
    swift_code              VARCHAR(20),
    bank_branch             VARCHAR(100),
    is_primary              BOOLEAN NOT NULL DEFAULT FALSE,
    active                  BOOLEAN NOT NULL DEFAULT TRUE,
    created_at              TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    updated_at              TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    created_by              UUID REFERENCES users(id),
    updated_by              UUID REFERENCES users(id)
);

CREATE INDEX idx_bank_accounts_employee ON bank_accounts(employee_id);
CREATE INDEX idx_bank_accounts_primary  ON bank_accounts(employee_id, is_primary);

-- ============================================================
-- CAREER_HISTORY (historique carrière)
-- ============================================================

CREATE TABLE career_history (
    id                     UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    employee_id            UUID NOT NULL REFERENCES employees(id) ON DELETE CASCADE,
    change_type            career_change_type NOT NULL,
    effective_date         DATE NOT NULL,

    -- Depuis (null sur HIRE)
    filiale_from_id        UUID REFERENCES filiales(id),
    department_from_id     UUID REFERENCES departments(id),
    position_from_id       UUID REFERENCES positions(id),
    contract_type_from     contract_type,
    employment_status_from employment_status,
    salary_from            NUMERIC(15, 2),

    -- Vers
    filiale_to_id          UUID REFERENCES filiales(id),
    department_to_id       UUID REFERENCES departments(id),
    position_to_id         UUID REFERENCES positions(id),
    contract_type_to       contract_type,
    employment_status_to   employment_status,
    salary_to              NUMERIC(15, 2),

    notes                  TEXT,
    approved_by            UUID REFERENCES users(id),
    created_at             TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    created_by             UUID REFERENCES users(id)
);

CREATE INDEX idx_career_history_employee       ON career_history(employee_id);
CREATE INDEX idx_career_history_effective_date ON career_history(effective_date DESC);
CREATE INDEX idx_career_history_change_type    ON career_history(change_type);

-- ============================================================
-- SEED : une ligne de séquence par filiale (compteur à 0)
-- ============================================================

INSERT INTO employee_number_sequences (filiale_id, current_value)
SELECT id, 0 FROM filiales;
