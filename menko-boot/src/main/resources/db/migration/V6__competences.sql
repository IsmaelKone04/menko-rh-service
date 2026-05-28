-- ============================================================
-- MENKO RH — Migration V6 : Compétences
-- Phase 3
-- Tables : skill_categories, skills,
--          position_required_skills, employee_skills
-- ============================================================

-- ============================================================
-- TYPE
-- ============================================================

CREATE TYPE skill_type AS ENUM ('TECHNICAL', 'MANAGERIAL', 'TRANSVERSAL');

-- ============================================================
-- SKILL_CATEGORIES
-- ============================================================

CREATE TABLE skill_categories (
    id          UUID       PRIMARY KEY DEFAULT gen_random_uuid(),
    code        VARCHAR(50)  NOT NULL UNIQUE,
    label       VARCHAR(100) NOT NULL,
    type        skill_type   NOT NULL,
    description TEXT,
    active      BOOLEAN      NOT NULL DEFAULT TRUE
);

CREATE INDEX idx_skill_categories_type ON skill_categories(type);

-- ============================================================
-- SKILLS (référentiel)
-- ============================================================

CREATE TABLE skills (
    id          UUID         PRIMARY KEY DEFAULT gen_random_uuid(),
    category_id UUID         NOT NULL REFERENCES skill_categories(id) ON DELETE RESTRICT,
    code        VARCHAR(50)  NOT NULL UNIQUE,
    label       VARCHAR(150) NOT NULL,
    description TEXT,
    active      BOOLEAN      NOT NULL DEFAULT TRUE,
    created_at  TIMESTAMPTZ  NOT NULL DEFAULT NOW(),
    updated_at  TIMESTAMPTZ  NOT NULL DEFAULT NOW()
);

CREATE INDEX idx_skills_category ON skills(category_id);
CREATE INDEX idx_skills_active   ON skills(active);

-- ============================================================
-- POSITION_REQUIRED_SKILLS
-- Lie un poste à une compétence avec un niveau minimum requis.
-- ============================================================

CREATE TABLE position_required_skills (
    position_id    UUID    NOT NULL REFERENCES positions(id) ON DELETE CASCADE,
    skill_id       UUID    NOT NULL REFERENCES skills(id)   ON DELETE CASCADE,
    required_level INTEGER NOT NULL CHECK (required_level BETWEEN 1 AND 5),
    PRIMARY KEY (position_id, skill_id)
);

CREATE INDEX idx_pos_req_skills_position ON position_required_skills(position_id);
CREATE INDEX idx_pos_req_skills_skill    ON position_required_skills(skill_id);

-- ============================================================
-- EMPLOYEE_SKILLS
-- Compétence acquise par un employé, validée par un manager/RH.
-- Un employé ne peut avoir qu'une seule entrée par compétence
-- (contrainte UNIQUE) ; pour changer de niveau on met à jour.
-- ============================================================

CREATE TABLE employee_skills (
    id            UUID         PRIMARY KEY DEFAULT gen_random_uuid(),
    employee_id   UUID         NOT NULL REFERENCES employees(id) ON DELETE CASCADE,
    skill_id      UUID         NOT NULL REFERENCES skills(id)    ON DELETE RESTRICT,
    current_level INTEGER      NOT NULL CHECK (current_level BETWEEN 1 AND 5),
    notes         TEXT,
    validated_by  UUID         REFERENCES users(id),
    validated_at  TIMESTAMPTZ,
    created_at    TIMESTAMPTZ  NOT NULL DEFAULT NOW(),
    updated_at    TIMESTAMPTZ  NOT NULL DEFAULT NOW(),
    created_by    UUID         REFERENCES users(id),
    updated_by    UUID         REFERENCES users(id),
    CONSTRAINT uq_employee_skill UNIQUE (employee_id, skill_id)
);

CREATE INDEX idx_employee_skills_employee ON employee_skills(employee_id);
CREATE INDEX idx_employee_skills_skill    ON employee_skills(skill_id);
CREATE INDEX idx_employee_skills_level    ON employee_skills(employee_id, current_level);

-- ============================================================
-- SEED : quelques catégories et compétences de base
-- ============================================================

INSERT INTO skill_categories (code, label, type, description) VALUES
    ('DEV',         'Développement logiciel',  'TECHNICAL',    'Compétences en programmation et architecture'),
    ('DATA',        'Data & Analyse',           'TECHNICAL',    'Traitement et analyse de données'),
    ('INFRA',       'Infrastructure & Devops',  'TECHNICAL',    'Systèmes, réseaux, cloud'),
    ('MANAGEMENT',  'Management',               'MANAGERIAL',   'Compétences en gestion d''équipe'),
    ('LEADERSHIP',  'Leadership',               'MANAGERIAL',   'Vision, prise de décision, influence'),
    ('COMMUNICATION','Communication',           'TRANSVERSAL',  'Communication orale et écrite'),
    ('WORK_ETHIC',  'Rigueur & Organisation',   'TRANSVERSAL',  'Méthode, fiabilité, gestion du temps');
