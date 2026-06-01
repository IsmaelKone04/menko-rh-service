-- ============================================================
-- MENKO RH — Migration V7 : Congés & Absences
-- Phase 4
-- Tables : leave_types, leave_balances, leave_requests, holidays
-- ============================================================

-- ============================================================
-- TYPES POSTGRESQL
-- ============================================================

CREATE TYPE leave_request_status AS ENUM (
    'PENDING',           -- En attente du manager
    'MANAGER_APPROVED',  -- Validé manager, en attente RH
    'APPROVED',          -- Validé RH
    'REJECTED',          -- Refusé
    'CANCELLED'          -- Annulé par l'employé
);

-- ============================================================
-- LEAVE_TYPES (référentiel des types de congés)
-- ============================================================

CREATE TABLE leave_types (
    id                           UUID         PRIMARY KEY DEFAULT gen_random_uuid(),
    code                         VARCHAR(50)  NOT NULL UNIQUE,
    label                        VARCHAR(100) NOT NULL,
    paid                         BOOLEAN      NOT NULL DEFAULT TRUE,
    requires_medical_certificate BOOLEAN      NOT NULL DEFAULT FALSE,
    max_days_per_year            INTEGER,      -- NULL = pas de limite annuelle
    default_days                 INTEGER      NOT NULL DEFAULT 0,
    active                       BOOLEAN      NOT NULL DEFAULT TRUE
);

-- ============================================================
-- LEAVE_BALANCES (soldes par employé / type / année)
-- ============================================================

CREATE TABLE leave_balances (
    id             UUID           PRIMARY KEY DEFAULT gen_random_uuid(),
    employee_id    UUID           NOT NULL REFERENCES employees(id) ON DELETE CASCADE,
    leave_type_id  UUID           NOT NULL REFERENCES leave_types(id) ON DELETE RESTRICT,
    year           INTEGER        NOT NULL,
    total_days     DECIMAL(5,1)   NOT NULL DEFAULT 0,
    used_days      DECIMAL(5,1)   NOT NULL DEFAULT 0,
    pending_days   DECIMAL(5,1)   NOT NULL DEFAULT 0,
    updated_at     TIMESTAMPTZ    NOT NULL DEFAULT NOW(),
    CONSTRAINT uq_leave_balance UNIQUE (employee_id, leave_type_id, year),
    CONSTRAINT chk_balance_non_negative
        CHECK (total_days >= 0 AND used_days >= 0 AND pending_days >= 0)
);

CREATE INDEX idx_leave_balances_employee ON leave_balances(employee_id);
CREATE INDEX idx_leave_balances_year     ON leave_balances(year);

-- ============================================================
-- LEAVE_REQUESTS (demandes de congé)
-- ============================================================

CREATE TABLE leave_requests (
    id                   UUID                 PRIMARY KEY DEFAULT gen_random_uuid(),
    employee_id          UUID                 NOT NULL REFERENCES employees(id) ON DELETE RESTRICT,
    filiale_id           UUID                 NOT NULL REFERENCES filiales(id) ON DELETE RESTRICT,
    leave_type_id        UUID                 NOT NULL REFERENCES leave_types(id) ON DELETE RESTRICT,
    start_date           DATE                 NOT NULL,
    end_date             DATE                 NOT NULL,
    days_count           DECIMAL(5,1)         NOT NULL,
    half_day             BOOLEAN              NOT NULL DEFAULT FALSE,
    half_day_period      VARCHAR(2),           -- 'AM' ou 'PM' (obligatoire si half_day = TRUE)
    reason               TEXT,
    status               leave_request_status NOT NULL DEFAULT 'PENDING',
    -- Validation manager
    manager_id           UUID                 REFERENCES users(id) ON DELETE SET NULL,
    manager_comment      TEXT,
    manager_validated_at TIMESTAMPTZ,
    -- Validation RH
    rh_id                UUID                 REFERENCES users(id) ON DELETE SET NULL,
    rh_comment           TEXT,
    rh_validated_at      TIMESTAMPTZ,
    -- Pièce jointe (certificat médical, etc.)
    attachment_path      TEXT,
    created_by           UUID                 NOT NULL REFERENCES users(id) ON DELETE RESTRICT,
    created_at           TIMESTAMPTZ          NOT NULL DEFAULT NOW(),
    updated_at           TIMESTAMPTZ          NOT NULL DEFAULT NOW(),
    CONSTRAINT chk_date_order
        CHECK (end_date >= start_date),
    CONSTRAINT chk_days_positive
        CHECK (days_count > 0),
    CONSTRAINT chk_half_day_period
        CHECK (half_day = FALSE OR half_day_period IN ('AM', 'PM'))
);

CREATE INDEX idx_leave_requests_employee  ON leave_requests(employee_id);
CREATE INDEX idx_leave_requests_filiale   ON leave_requests(filiale_id);
CREATE INDEX idx_leave_requests_status    ON leave_requests(status);
CREATE INDEX idx_leave_requests_dates     ON leave_requests(start_date, end_date);

-- ============================================================
-- HOLIDAYS (jours fériés — NULL filiale_id = global)
-- ============================================================

CREATE TABLE holidays (
    id          UUID         PRIMARY KEY DEFAULT gen_random_uuid(),
    filiale_id  UUID         REFERENCES filiales(id) ON DELETE CASCADE,
    date        DATE         NOT NULL,
    label       VARCHAR(100) NOT NULL,
    recurring   BOOLEAN      NOT NULL DEFAULT FALSE,
    active      BOOLEAN      NOT NULL DEFAULT TRUE
);

-- Unicité : une seule entrée globale par date, une seule entrée par filiale+date
CREATE UNIQUE INDEX uq_holiday_global  ON holidays(date)            WHERE filiale_id IS NULL;
CREATE UNIQUE INDEX uq_holiday_filiale ON holidays(filiale_id, date) WHERE filiale_id IS NOT NULL;
CREATE INDEX idx_holidays_date         ON holidays(date);

-- ============================================================
-- NOUVELLES PERMISSIONS — Congés & Pointage
-- ============================================================

INSERT INTO permissions (id, code, description, module) VALUES
    ('33333333-0000-0000-0000-000000000016', 'LEAVE_BALANCE_READ', 'Consulter les soldes de congés', 'CONGES'),
    ('33333333-0000-0000-0000-000000000017', 'TIMESHEET_READ',     'Consulter les pointages',        'POINTAGE'),
    ('33333333-0000-0000-0000-000000000018', 'TIMESHEET_WRITE',    'Enregistrer les pointages',      'POINTAGE'),
    ('33333333-0000-0000-0000-000000000019', 'OVERTIME_APPROVE',   'Approuver les heures supplémentaires', 'POINTAGE');

-- SUPER_ADMIN (toutes)
INSERT INTO role_permissions (role_id, permission_id)
SELECT '22222222-0000-0000-0000-000000000001', id
FROM permissions
WHERE code IN ('LEAVE_BALANCE_READ', 'TIMESHEET_READ', 'TIMESHEET_WRITE', 'OVERTIME_APPROVE');

-- ADMIN_RH
INSERT INTO role_permissions (role_id, permission_id) VALUES
    ('22222222-0000-0000-0000-000000000002', '33333333-0000-0000-0000-000000000016'),
    ('22222222-0000-0000-0000-000000000002', '33333333-0000-0000-0000-000000000017'),
    ('22222222-0000-0000-0000-000000000002', '33333333-0000-0000-0000-000000000018'),
    ('22222222-0000-0000-0000-000000000002', '33333333-0000-0000-0000-000000000019');

-- RESPONSABLE_FILIALE
INSERT INTO role_permissions (role_id, permission_id) VALUES
    ('22222222-0000-0000-0000-000000000003', '33333333-0000-0000-0000-000000000016'),
    ('22222222-0000-0000-0000-000000000003', '33333333-0000-0000-0000-000000000017');

-- MANAGER
INSERT INTO role_permissions (role_id, permission_id) VALUES
    ('22222222-0000-0000-0000-000000000005', '33333333-0000-0000-0000-000000000016'),
    ('22222222-0000-0000-0000-000000000005', '33333333-0000-0000-0000-000000000017'),
    ('22222222-0000-0000-0000-000000000005', '33333333-0000-0000-0000-000000000019');

-- EMPLOYE : peut voir son solde et s'auto-pointer
INSERT INTO role_permissions (role_id, permission_id) VALUES
    ('22222222-0000-0000-0000-000000000007', '33333333-0000-0000-0000-000000000016'),
    ('22222222-0000-0000-0000-000000000007', '33333333-0000-0000-0000-000000000018');

-- ============================================================
-- SEEDS : TYPES DE CONGÉS
-- ============================================================

INSERT INTO leave_types (id, code, label, paid, requires_medical_certificate, max_days_per_year, default_days) VALUES
    ('77777777-0000-0000-0000-000000000001', 'ANNUAL',       'Congé annuel',              TRUE,  FALSE, 30,   30),
    ('77777777-0000-0000-0000-000000000002', 'SICK',         'Congé maladie',             TRUE,  TRUE,  90,   0),
    ('77777777-0000-0000-0000-000000000003', 'MATERNITY',    'Congé maternité',           TRUE,  FALSE, 98,   98),
    ('77777777-0000-0000-0000-000000000004', 'PATERNITY',    'Congé paternité',           TRUE,  FALSE, 10,   10),
    ('77777777-0000-0000-0000-000000000005', 'BEREAVEMENT',  'Congé de deuil',            TRUE,  FALSE, 5,    5),
    ('77777777-0000-0000-0000-000000000006', 'UNPAID',       'Congé sans solde',          FALSE, FALSE, NULL, 0),
    ('77777777-0000-0000-0000-000000000007', 'PERMISSION',   'Permission exceptionnelle', TRUE,  FALSE, 3,    0),
    ('77777777-0000-0000-0000-000000000008', 'COMPENSATORY', 'Congé de récupération',     TRUE,  FALSE, NULL, 0);

-- ============================================================
-- SEEDS : JOURS FÉRIÉS CÔTE D'IVOIRE 2026 (globaux)
-- ============================================================

INSERT INTO holidays (filiale_id, date, label, recurring, active) VALUES
    -- Jours fériés fixes (recurring = TRUE)
    (NULL, '2026-01-01', 'Nouvel An',                        TRUE,  TRUE),
    (NULL, '2026-05-01', 'Fête du Travail',                  TRUE,  TRUE),
    (NULL, '2026-08-07', 'Fête de l''Indépendance',          TRUE,  TRUE),
    (NULL, '2026-08-15', 'Assomption',                       TRUE,  TRUE),
    (NULL, '2026-11-01', 'Toussaint',                        TRUE,  TRUE),
    (NULL, '2026-11-15', 'Journée nationale de la paix',     TRUE,  TRUE),
    (NULL, '2026-12-25', 'Noël',                             TRUE,  TRUE),
    -- Fêtes chrétiennes mobiles 2026 (Easter 2026 = 05 avril)
    (NULL, '2026-04-06', 'Lundi de Pâques',                  FALSE, TRUE),
    (NULL, '2026-05-14', 'Ascension',                        FALSE, TRUE),
    (NULL, '2026-05-25', 'Lundi de Pentecôte',               FALSE, TRUE),
    -- Fêtes islamiques 2026 (dates approximatives — à ajuster par les admins)
    (NULL, '2026-03-20', 'Aïd el-Fitr (fin du Ramadan)',     FALSE, TRUE),
    (NULL, '2026-05-27', 'Aïd el-Adha (Tabaski)',            FALSE, TRUE),
    (NULL, '2026-09-05', 'Maouloud (Naissance du Prophète)', FALSE, TRUE);
