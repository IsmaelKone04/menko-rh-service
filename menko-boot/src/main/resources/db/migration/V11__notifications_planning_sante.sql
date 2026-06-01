-- =====================================================
-- V11 — Notifications, Planning & Santé au travail
-- Module 16 : Notifications & Alertes
-- Module 17 : Santé & Sécurité au travail
-- Module 18 : Planning & Gestion des shifts
-- =====================================================

-- ──────────────────────────────────────────
-- MODULE 16 : Notifications
-- ──────────────────────────────────────────

CREATE TABLE notifications (
    id              UUID    PRIMARY KEY DEFAULT gen_random_uuid(),
    recipient_id    UUID    NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    filiale_id      UUID    REFERENCES filiales(id) ON DELETE SET NULL,
    type            VARCHAR(100) NOT NULL,
    title           VARCHAR(255) NOT NULL,
    body            TEXT         NOT NULL,
    read            BOOLEAN      NOT NULL DEFAULT FALSE,
    read_at         TIMESTAMP WITH TIME ZONE,
    reference_type  VARCHAR(100),
    reference_id    UUID,
    created_at      TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT NOW()
);

CREATE TABLE notification_templates (
    id              UUID    PRIMARY KEY DEFAULT gen_random_uuid(),
    filiale_id      UUID    NOT NULL REFERENCES filiales(id) ON DELETE CASCADE,
    event_type      VARCHAR(100) NOT NULL,
    title_template  TEXT         NOT NULL,
    body_template   TEXT         NOT NULL,
    enabled         BOOLEAN      NOT NULL DEFAULT TRUE,
    created_at      TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT NOW(),
    updated_at      TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT NOW(),
    UNIQUE (filiale_id, event_type)
);

CREATE TABLE webhook_configs (
    id          UUID    PRIMARY KEY DEFAULT gen_random_uuid(),
    filiale_id  UUID    NOT NULL REFERENCES filiales(id) ON DELETE CASCADE,
    url         VARCHAR(500) NOT NULL,
    secret      VARCHAR(255),
    events      TEXT         NOT NULL DEFAULT '[]',
    enabled     BOOLEAN      NOT NULL DEFAULT TRUE,
    created_at  TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT NOW(),
    updated_at  TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT NOW()
);

CREATE TABLE webhook_delivery_logs (
    id                  UUID    PRIMARY KEY DEFAULT gen_random_uuid(),
    webhook_config_id   UUID    NOT NULL REFERENCES webhook_configs(id) ON DELETE CASCADE,
    event_type          VARCHAR(100) NOT NULL,
    payload             TEXT         NOT NULL,
    http_status         INTEGER,
    response_body       TEXT,
    attempt_count       INTEGER      NOT NULL DEFAULT 1,
    delivered_at        TIMESTAMP WITH TIME ZONE,
    error_message       TEXT,
    created_at          TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT NOW()
);

-- ──────────────────────────────────────────
-- MODULE 17 : Santé & Sécurité au travail
-- ──────────────────────────────────────────

CREATE TABLE medical_visits (
    id              UUID    PRIMARY KEY DEFAULT gen_random_uuid(),
    employee_id     UUID    NOT NULL REFERENCES employees(id) ON DELETE CASCADE,
    filiale_id      UUID    NOT NULL REFERENCES filiales(id) ON DELETE CASCADE,
    visit_date      DATE    NOT NULL,
    visit_type      VARCHAR(50) NOT NULL
                        CHECK (visit_type IN ('EMBAUCHE','PERIODIQUE','REPRISE','SPONTANEE')),
    result          VARCHAR(50) NOT NULL
                        CHECK (result IN ('APTE','APTE_RESTRICTIONS','INAPTE_TEMPORAIRE','INAPTE')),
    doctor_name     VARCHAR(255),
    next_visit_date DATE,
    restrictions    TEXT,
    notes           TEXT,
    created_by      UUID    NOT NULL REFERENCES users(id),
    created_at      TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT NOW(),
    updated_at      TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT NOW()
);

CREATE TABLE work_accidents (
    id                      UUID    PRIMARY KEY DEFAULT gen_random_uuid(),
    employee_id             UUID    NOT NULL REFERENCES employees(id) ON DELETE CASCADE,
    filiale_id              UUID    NOT NULL REFERENCES filiales(id) ON DELETE CASCADE,
    accident_date           DATE    NOT NULL,
    declaration_date        DATE,
    description             TEXT    NOT NULL,
    severity                VARCHAR(50) NOT NULL
                                CHECK (severity IN ('BENIN','MOYEN','GRAVE','MORTEL')),
    work_stoppage_days      INTEGER NOT NULL DEFAULT 0,
    witness_names           TEXT,
    location                VARCHAR(255),
    cnps_declared           BOOLEAN NOT NULL DEFAULT FALSE,
    cnps_declaration_date   DATE,
    status                  VARCHAR(50) NOT NULL DEFAULT 'DECLARED'
                                CHECK (status IN ('DECLARED','UNDER_INVESTIGATION','CLOSED')),
    created_by              UUID    NOT NULL REFERENCES users(id),
    created_at              TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT NOW(),
    updated_at              TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT NOW()
);

CREATE TABLE safety_sheets (
    id                      UUID    PRIMARY KEY DEFAULT gen_random_uuid(),
    position_id             UUID    NOT NULL REFERENCES positions(id) ON DELETE CASCADE,
    filiale_id              UUID    NOT NULL REFERENCES filiales(id) ON DELETE CASCADE,
    title                   VARCHAR(255) NOT NULL,
    risks                   TEXT,
    protective_equipment    TEXT,
    emergency_procedures    TEXT,
    specific_instructions   TEXT,
    version                 INTEGER NOT NULL DEFAULT 1,
    active                  BOOLEAN NOT NULL DEFAULT TRUE,
    created_by              UUID    NOT NULL REFERENCES users(id),
    created_at              TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT NOW(),
    updated_at              TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT NOW()
);

-- ──────────────────────────────────────────
-- MODULE 18 : Planning & Gestion des shifts
-- ──────────────────────────────────────────

CREATE TABLE shift_types (
    id                      UUID    PRIMARY KEY DEFAULT gen_random_uuid(),
    filiale_id              UUID    NOT NULL REFERENCES filiales(id) ON DELETE CASCADE,
    name                    VARCHAR(100) NOT NULL,
    start_time              TIME    NOT NULL,
    end_time                TIME    NOT NULL,
    break_duration_minutes  INTEGER NOT NULL DEFAULT 0,
    color                   VARCHAR(20),
    active                  BOOLEAN NOT NULL DEFAULT TRUE,
    created_at              TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT NOW(),
    updated_at              TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT NOW(),
    UNIQUE (filiale_id, name)
);

CREATE TABLE weekly_schedules (
    id              UUID    PRIMARY KEY DEFAULT gen_random_uuid(),
    filiale_id      UUID    NOT NULL REFERENCES filiales(id) ON DELETE CASCADE,
    department_id   UUID    NOT NULL REFERENCES departments(id) ON DELETE CASCADE,
    week_start      DATE    NOT NULL,
    status          VARCHAR(50) NOT NULL DEFAULT 'DRAFT'
                        CHECK (status IN ('DRAFT','PUBLISHED','ARCHIVED')),
    created_by      UUID    NOT NULL REFERENCES users(id),
    published_at    TIMESTAMP WITH TIME ZONE,
    created_at      TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT NOW(),
    updated_at      TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT NOW(),
    UNIQUE (filiale_id, department_id, week_start)
);

CREATE TABLE shift_assignments (
    id              UUID    PRIMARY KEY DEFAULT gen_random_uuid(),
    schedule_id     UUID    NOT NULL REFERENCES weekly_schedules(id) ON DELETE CASCADE,
    employee_id     UUID    NOT NULL REFERENCES employees(id) ON DELETE CASCADE,
    shift_type_id   UUID    NOT NULL REFERENCES shift_types(id),
    day_date        DATE    NOT NULL,
    notes           TEXT,
    created_at      TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT NOW(),
    updated_at      TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT NOW(),
    UNIQUE (schedule_id, employee_id, day_date)
);

-- ──────────────────────────────────────────
-- Index de performance
-- ──────────────────────────────────────────

CREATE INDEX idx_notifications_recipient       ON notifications(recipient_id);
CREATE INDEX idx_notifications_unread          ON notifications(recipient_id, read) WHERE read = FALSE;
CREATE INDEX idx_notifications_filiale         ON notifications(filiale_id);

CREATE INDEX idx_notif_templates_filiale       ON notification_templates(filiale_id);

CREATE INDEX idx_webhook_configs_filiale       ON webhook_configs(filiale_id);
CREATE INDEX idx_webhook_logs_config           ON webhook_delivery_logs(webhook_config_id);
CREATE INDEX idx_webhook_logs_created          ON webhook_delivery_logs(created_at DESC);

CREATE INDEX idx_medical_visits_employee       ON medical_visits(employee_id);
CREATE INDEX idx_medical_visits_filiale        ON medical_visits(filiale_id);
CREATE INDEX idx_medical_visits_next_date      ON medical_visits(next_visit_date);

CREATE INDEX idx_work_accidents_employee       ON work_accidents(employee_id);
CREATE INDEX idx_work_accidents_filiale        ON work_accidents(filiale_id);
CREATE INDEX idx_work_accidents_status         ON work_accidents(status);

CREATE INDEX idx_safety_sheets_filiale         ON safety_sheets(filiale_id);
CREATE INDEX idx_safety_sheets_position        ON safety_sheets(position_id);

CREATE INDEX idx_shift_types_filiale           ON shift_types(filiale_id);

CREATE INDEX idx_weekly_schedules_filiale      ON weekly_schedules(filiale_id);
CREATE INDEX idx_weekly_schedules_dept_week    ON weekly_schedules(department_id, week_start);
CREATE INDEX idx_weekly_schedules_status       ON weekly_schedules(status);

CREATE INDEX idx_shift_assignments_schedule    ON shift_assignments(schedule_id);
CREATE INDEX idx_shift_assignments_employee    ON shift_assignments(employee_id);
CREATE INDEX idx_shift_assignments_day         ON shift_assignments(day_date);
