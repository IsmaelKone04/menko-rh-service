-- ============================================================
-- MENKO RH — Migration V8 : Pointage & Présence
-- Phase 4
-- Tables : timesheets, overtime_requests
-- ============================================================

-- ============================================================
-- TYPES POSTGRESQL
-- ============================================================

CREATE TYPE timesheet_status AS ENUM (
    'PRESENT',   -- Présent dans les délais
    'ABSENT',    -- Absent non justifié
    'LATE',      -- En retard
    'HALF_DAY',  -- Demi-journée présente
    'REMOTE',    -- Télétravail
    'ON_LEAVE',  -- En congé (lié à leave_requests)
    'HOLIDAY'    -- Jour férié
);

CREATE TYPE overtime_status AS ENUM (
    'PENDING',   -- En attente d'approbation
    'APPROVED',  -- Approuvé par le manager
    'REJECTED',  -- Refusé
    'CANCELLED'  -- Annulé par l'employé
);

-- ============================================================
-- TIMESHEETS (pointages quotidiens)
-- ============================================================

CREATE TABLE timesheets (
    id                     UUID             PRIMARY KEY DEFAULT gen_random_uuid(),
    employee_id            UUID             NOT NULL REFERENCES employees(id) ON DELETE RESTRICT,
    filiale_id             UUID             NOT NULL REFERENCES filiales(id) ON DELETE RESTRICT,
    date                   DATE             NOT NULL,
    check_in               TIMESTAMPTZ,
    check_out              TIMESTAMPTZ,
    planned_check_in       TIME,            -- heure théorique d'arrivée
    planned_check_out      TIME,            -- heure théorique de départ
    break_duration_minutes INTEGER          NOT NULL DEFAULT 60,
    worked_minutes         INTEGER,         -- calculé : (check_out - check_in) - break
    late_minutes           INTEGER          NOT NULL DEFAULT 0,
    overtime_minutes       INTEGER          NOT NULL DEFAULT 0,
    status                 timesheet_status NOT NULL DEFAULT 'ABSENT',
    leave_request_id       UUID             REFERENCES leave_requests(id) ON DELETE SET NULL,
    notes                  TEXT,
    validated_by           UUID             REFERENCES users(id) ON DELETE SET NULL,
    validated_at           TIMESTAMPTZ,
    created_at             TIMESTAMPTZ      NOT NULL DEFAULT NOW(),
    updated_at             TIMESTAMPTZ      NOT NULL DEFAULT NOW(),
    CONSTRAINT uq_timesheet_employee_date
        UNIQUE (employee_id, date),
    CONSTRAINT chk_checkout_after_checkin
        CHECK (check_out IS NULL OR check_in IS NULL OR check_out > check_in),
    CONSTRAINT chk_worked_non_negative
        CHECK (worked_minutes IS NULL OR worked_minutes >= 0),
    CONSTRAINT chk_late_non_negative
        CHECK (late_minutes >= 0),
    CONSTRAINT chk_overtime_non_negative
        CHECK (overtime_minutes >= 0)
);

CREATE INDEX idx_timesheets_employee ON timesheets(employee_id);
CREATE INDEX idx_timesheets_filiale  ON timesheets(filiale_id);
CREATE INDEX idx_timesheets_date     ON timesheets(date);
CREATE INDEX idx_timesheets_status   ON timesheets(status);

-- ============================================================
-- OVERTIME_REQUESTS (demandes d'heures supplémentaires)
-- ============================================================

CREATE TABLE overtime_requests (
    id              UUID            PRIMARY KEY DEFAULT gen_random_uuid(),
    employee_id     UUID            NOT NULL REFERENCES employees(id) ON DELETE RESTRICT,
    filiale_id      UUID            NOT NULL REFERENCES filiales(id) ON DELETE RESTRICT,
    date            DATE            NOT NULL,
    planned_hours   DECIMAL(4,1)    NOT NULL,
    actual_hours    DECIMAL(4,1),   -- renseigné après exécution
    reason          TEXT            NOT NULL,
    status          overtime_status NOT NULL DEFAULT 'PENDING',
    manager_id      UUID            REFERENCES users(id) ON DELETE SET NULL,
    manager_comment TEXT,
    validated_at    TIMESTAMPTZ,
    created_by      UUID            NOT NULL REFERENCES users(id) ON DELETE RESTRICT,
    created_at      TIMESTAMPTZ     NOT NULL DEFAULT NOW(),
    updated_at      TIMESTAMPTZ     NOT NULL DEFAULT NOW(),
    CONSTRAINT chk_planned_hours_positive
        CHECK (planned_hours > 0),
    CONSTRAINT chk_actual_hours_positive
        CHECK (actual_hours IS NULL OR actual_hours > 0)
);

CREATE INDEX idx_overtime_employee ON overtime_requests(employee_id);
CREATE INDEX idx_overtime_filiale  ON overtime_requests(filiale_id);
CREATE INDEX idx_overtime_status   ON overtime_requests(status);
CREATE INDEX idx_overtime_date     ON overtime_requests(date);
