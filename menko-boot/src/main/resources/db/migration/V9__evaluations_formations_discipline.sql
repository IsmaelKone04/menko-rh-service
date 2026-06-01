-- =============================================================================
-- V9 — Évaluations, Formations & Discipline
-- Phase 5
-- =============================================================================

-- ---------------------------------------------------------------------------
-- MODULE 5 — ÉVALUATIONS
-- ---------------------------------------------------------------------------

CREATE TABLE evaluation_templates (
    id          UUID        NOT NULL DEFAULT gen_random_uuid(),
    name        VARCHAR(150) NOT NULL,
    type        VARCHAR(30)  NOT NULL CHECK (type IN ('ANNUAL','SEMI_ANNUAL','ON_DEMAND')),
    filiale_id  UUID         REFERENCES filiales(id) ON DELETE SET NULL,
    active      BOOLEAN      NOT NULL DEFAULT TRUE,
    created_at  TIMESTAMPTZ  NOT NULL DEFAULT NOW(),
    updated_at  TIMESTAMPTZ  NOT NULL DEFAULT NOW(),
    CONSTRAINT pk_evaluation_templates PRIMARY KEY (id)
);

CREATE TABLE evaluation_criteria (
    id              UUID         NOT NULL DEFAULT gen_random_uuid(),
    template_id     UUID         NOT NULL REFERENCES evaluation_templates(id) ON DELETE CASCADE,
    name            VARCHAR(150) NOT NULL,
    description     TEXT,
    max_score       NUMERIC(5,2) NOT NULL DEFAULT 10,
    weight          NUMERIC(5,2) NOT NULL DEFAULT 1,
    display_order   INT          NOT NULL DEFAULT 0,
    CONSTRAINT pk_evaluation_criteria PRIMARY KEY (id)
);

CREATE TABLE evaluations (
    id                      UUID         NOT NULL DEFAULT gen_random_uuid(),
    employee_id             UUID         NOT NULL REFERENCES employees(id) ON DELETE CASCADE,
    template_id             UUID         NOT NULL REFERENCES evaluation_templates(id),
    filiale_id              UUID         NOT NULL REFERENCES filiales(id),
    evaluator_id            UUID         REFERENCES users(id) ON DELETE SET NULL,
    period_start            DATE         NOT NULL,
    period_end              DATE         NOT NULL,
    type                    VARCHAR(30)  NOT NULL CHECK (type IN ('ANNUAL','SEMI_ANNUAL','ON_DEMAND')),
    status                  VARCHAR(30)  NOT NULL DEFAULT 'DRAFT'
                                CHECK (status IN ('DRAFT','IN_PROGRESS','MANAGER_REVIEW','RH_REVIEW','COMPLETED')),
    overall_score           NUMERIC(5,2),
    manager_comment         TEXT,
    rh_comment              TEXT,
    submitted_at            TIMESTAMPTZ,
    manager_validated_at    TIMESTAMPTZ,
    rh_validated_at         TIMESTAMPTZ,
    created_at              TIMESTAMPTZ  NOT NULL DEFAULT NOW(),
    updated_at              TIMESTAMPTZ  NOT NULL DEFAULT NOW(),
    CONSTRAINT pk_evaluations PRIMARY KEY (id),
    CONSTRAINT chk_eval_period CHECK (period_end >= period_start)
);

CREATE TABLE evaluation_scores (
    id              UUID         NOT NULL DEFAULT gen_random_uuid(),
    evaluation_id   UUID         NOT NULL REFERENCES evaluations(id) ON DELETE CASCADE,
    criteria_id     UUID         NOT NULL REFERENCES evaluation_criteria(id),
    score           NUMERIC(5,2) NOT NULL,
    comment         TEXT,
    CONSTRAINT pk_evaluation_scores PRIMARY KEY (id),
    CONSTRAINT uq_eval_criteria UNIQUE (evaluation_id, criteria_id)
);

CREATE TABLE objectives (
    id                      UUID         NOT NULL DEFAULT gen_random_uuid(),
    employee_id             UUID         NOT NULL REFERENCES employees(id) ON DELETE CASCADE,
    filiale_id              UUID         NOT NULL REFERENCES filiales(id),
    title                   VARCHAR(200) NOT NULL,
    description             TEXT,
    target_date             DATE         NOT NULL,
    status                  VARCHAR(30)  NOT NULL DEFAULT 'PENDING'
                                CHECK (status IN ('PENDING','IN_PROGRESS','COMPLETED','CANCELLED')),
    created_by              UUID         REFERENCES users(id) ON DELETE SET NULL,
    manager_validated_at    TIMESTAMPTZ,
    created_at              TIMESTAMPTZ  NOT NULL DEFAULT NOW(),
    updated_at              TIMESTAMPTZ  NOT NULL DEFAULT NOW(),
    CONSTRAINT pk_objectives PRIMARY KEY (id)
);

CREATE TABLE objective_progress (
    id              UUID         NOT NULL DEFAULT gen_random_uuid(),
    objective_id    UUID         NOT NULL REFERENCES objectives(id) ON DELETE CASCADE,
    note            TEXT         NOT NULL,
    progress_pct    INT          NOT NULL DEFAULT 0 CHECK (progress_pct BETWEEN 0 AND 100),
    noted_by        UUID         REFERENCES users(id) ON DELETE SET NULL,
    noted_at        TIMESTAMPTZ  NOT NULL DEFAULT NOW(),
    CONSTRAINT pk_objective_progress PRIMARY KEY (id)
);

-- ---------------------------------------------------------------------------
-- MODULE 10 — FORMATIONS
-- ---------------------------------------------------------------------------

CREATE TABLE training_catalog (
    id              UUID         NOT NULL DEFAULT gen_random_uuid(),
    title           VARCHAR(200) NOT NULL,
    description     TEXT,
    type            VARCHAR(20)  NOT NULL CHECK (type IN ('INTERNAL','EXTERNAL')),
    duration_hours  INT          NOT NULL DEFAULT 0,
    cost            NUMERIC(12,2),
    provider        VARCHAR(150),
    filiale_id      UUID         REFERENCES filiales(id) ON DELETE SET NULL,
    active          BOOLEAN      NOT NULL DEFAULT TRUE,
    created_at      TIMESTAMPTZ  NOT NULL DEFAULT NOW(),
    updated_at      TIMESTAMPTZ  NOT NULL DEFAULT NOW(),
    CONSTRAINT pk_training_catalog PRIMARY KEY (id)
);

CREATE TABLE training_sessions (
    id                  UUID         NOT NULL DEFAULT gen_random_uuid(),
    catalog_id          UUID         NOT NULL REFERENCES training_catalog(id) ON DELETE CASCADE,
    start_date          DATE         NOT NULL,
    end_date            DATE         NOT NULL,
    location            VARCHAR(200),
    max_participants    INT          NOT NULL DEFAULT 20,
    status              VARCHAR(20)  NOT NULL DEFAULT 'PLANNED'
                            CHECK (status IN ('PLANNED','IN_PROGRESS','COMPLETED','CANCELLED')),
    created_at          TIMESTAMPTZ  NOT NULL DEFAULT NOW(),
    updated_at          TIMESTAMPTZ  NOT NULL DEFAULT NOW(),
    CONSTRAINT pk_training_sessions PRIMARY KEY (id),
    CONSTRAINT chk_session_dates CHECK (end_date >= start_date)
);

CREATE TABLE training_enrollments (
    id                  UUID         NOT NULL DEFAULT gen_random_uuid(),
    session_id          UUID         NOT NULL REFERENCES training_sessions(id) ON DELETE CASCADE,
    employee_id         UUID         NOT NULL REFERENCES employees(id) ON DELETE CASCADE,
    status              VARCHAR(20)  NOT NULL DEFAULT 'PENDING'
                            CHECK (status IN ('PENDING','CONFIRMED','COMPLETED','ABSENT')),
    completion_date     DATE,
    score               NUMERIC(5,2),
    enrolled_at         TIMESTAMPTZ  NOT NULL DEFAULT NOW(),
    CONSTRAINT pk_training_enrollments PRIMARY KEY (id),
    CONSTRAINT uq_enrollment UNIQUE (session_id, employee_id)
);

CREATE TABLE training_plans (
    id              UUID         NOT NULL DEFAULT gen_random_uuid(),
    filiale_id      UUID         NOT NULL REFERENCES filiales(id) ON DELETE CASCADE,
    year            INT          NOT NULL,
    budget          NUMERIC(14,2),
    status          VARCHAR(20)  NOT NULL DEFAULT 'DRAFT'
                        CHECK (status IN ('DRAFT','APPROVED')),
    approved_by     UUID         REFERENCES users(id) ON DELETE SET NULL,
    approved_at     TIMESTAMPTZ,
    created_at      TIMESTAMPTZ  NOT NULL DEFAULT NOW(),
    updated_at      TIMESTAMPTZ  NOT NULL DEFAULT NOW(),
    CONSTRAINT pk_training_plans PRIMARY KEY (id),
    CONSTRAINT uq_plan_filiale_year UNIQUE (filiale_id, year)
);

CREATE TABLE training_plan_items (
    id                  UUID         NOT NULL DEFAULT gen_random_uuid(),
    plan_id             UUID         NOT NULL REFERENCES training_plans(id) ON DELETE CASCADE,
    catalog_id          UUID         NOT NULL REFERENCES training_catalog(id),
    planned_sessions    INT          NOT NULL DEFAULT 1,
    allocated_budget    NUMERIC(12,2),
    CONSTRAINT pk_training_plan_items PRIMARY KEY (id),
    CONSTRAINT uq_plan_item UNIQUE (plan_id, catalog_id)
);

CREATE TABLE certifications (
    id              UUID         NOT NULL DEFAULT gen_random_uuid(),
    employee_id     UUID         NOT NULL REFERENCES employees(id) ON DELETE CASCADE,
    name            VARCHAR(200) NOT NULL,
    issuer          VARCHAR(150),
    obtained_date   DATE         NOT NULL,
    expiry_date     DATE,
    session_id      UUID         REFERENCES training_sessions(id) ON DELETE SET NULL,
    created_at      TIMESTAMPTZ  NOT NULL DEFAULT NOW(),
    CONSTRAINT pk_certifications PRIMARY KEY (id)
);

-- ---------------------------------------------------------------------------
-- MODULE 12 — DISCIPLINE & SANCTIONS
-- ---------------------------------------------------------------------------

CREATE TABLE disciplinary_types (
    id                  UUID         NOT NULL DEFAULT gen_random_uuid(),
    name                VARCHAR(150) NOT NULL,
    code                VARCHAR(30)  NOT NULL CHECK (code IN ('WARNING','SUSPENSION','DISMISSAL')),
    description         TEXT,
    legal_delay_days    INT          NOT NULL DEFAULT 0,
    active              BOOLEAN      NOT NULL DEFAULT TRUE,
    CONSTRAINT pk_disciplinary_types PRIMARY KEY (id),
    CONSTRAINT uq_disciplinary_type_code UNIQUE (code)
);

CREATE TABLE disciplinary_records (
    id                          UUID         NOT NULL DEFAULT gen_random_uuid(),
    employee_id                 UUID         NOT NULL REFERENCES employees(id) ON DELETE CASCADE,
    filiale_id                  UUID         NOT NULL REFERENCES filiales(id),
    type_id                     UUID         NOT NULL REFERENCES disciplinary_types(id),
    description                 TEXT         NOT NULL,
    incident_date               DATE         NOT NULL,
    notification_date           DATE,
    status                      VARCHAR(20)  NOT NULL DEFAULT 'DRAFT'
                                    CHECK (status IN ('DRAFT','NOTIFIED','APPEALED','CLOSED')),
    created_by                  UUID         REFERENCES users(id) ON DELETE SET NULL,
    rh_validated_by             UUID         REFERENCES users(id) ON DELETE SET NULL,
    direction_validated_by      UUID         REFERENCES users(id) ON DELETE SET NULL,
    rh_validated_at             TIMESTAMPTZ,
    direction_validated_at      TIMESTAMPTZ,
    created_at                  TIMESTAMPTZ  NOT NULL DEFAULT NOW(),
    updated_at                  TIMESTAMPTZ  NOT NULL DEFAULT NOW(),
    CONSTRAINT pk_disciplinary_records PRIMARY KEY (id)
);

CREATE TABLE disciplinary_attachments (
    id              UUID         NOT NULL DEFAULT gen_random_uuid(),
    record_id       UUID         NOT NULL REFERENCES disciplinary_records(id) ON DELETE CASCADE,
    file_name       VARCHAR(255) NOT NULL,
    file_path       VARCHAR(512) NOT NULL,
    file_size       BIGINT       NOT NULL,
    file_type       VARCHAR(100) NOT NULL,
    uploaded_by     UUID         REFERENCES users(id) ON DELETE SET NULL,
    uploaded_at     TIMESTAMPTZ  NOT NULL DEFAULT NOW(),
    CONSTRAINT pk_disciplinary_attachments PRIMARY KEY (id)
);

-- ---------------------------------------------------------------------------
-- DONNÉES DE RÉFÉRENCE — types disciplinaires de base
-- ---------------------------------------------------------------------------

INSERT INTO disciplinary_types (id, name, code, description, legal_delay_days) VALUES
    (gen_random_uuid(), 'Avertissement',  'WARNING',    'Sanction écrite légère',                     2),
    (gen_random_uuid(), 'Mise à pied',    'SUSPENSION',  'Suspension temporaire sans rémunération',    5),
    (gen_random_uuid(), 'Licenciement',   'DISMISSAL',   'Rupture du contrat de travail pour faute',  30);

-- ---------------------------------------------------------------------------
-- INDEX
-- ---------------------------------------------------------------------------

CREATE INDEX idx_evaluations_employee  ON evaluations(employee_id);
CREATE INDEX idx_evaluations_filiale   ON evaluations(filiale_id);
CREATE INDEX idx_evaluations_status    ON evaluations(status);
CREATE INDEX idx_objectives_employee   ON objectives(employee_id);
CREATE INDEX idx_training_sessions_cat ON training_sessions(catalog_id);
CREATE INDEX idx_enrollments_employee  ON training_enrollments(employee_id);
CREATE INDEX idx_certifications_emp    ON certifications(employee_id);
CREATE INDEX idx_disciplinary_employee ON disciplinary_records(employee_id);
CREATE INDEX idx_disciplinary_filiale  ON disciplinary_records(filiale_id);
CREATE INDEX idx_disciplinary_status   ON disciplinary_records(status);
