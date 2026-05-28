-- ============================================================
-- MENKO RH — Migration V5 : Documents RH
-- Phase 3
-- Tables : document_categories, employee_documents
-- ============================================================

-- ============================================================
-- DOCUMENT_CATEGORIES
-- ============================================================

CREATE TABLE document_categories (
    id                      UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    code                    VARCHAR(50)  NOT NULL UNIQUE,
    label                   VARCHAR(100) NOT NULL,
    description             TEXT,
    requires_sensitive_role BOOLEAN      NOT NULL DEFAULT FALSE,
    active                  BOOLEAN      NOT NULL DEFAULT TRUE
);

-- ============================================================
-- EMPLOYEE_DOCUMENTS
-- Versioning : chaque nouvel upload d'un même type incrémente
-- `version`. L'ancienne version passe à is_active = FALSE.
-- ============================================================

CREATE TABLE employee_documents (
    id           UUID         PRIMARY KEY DEFAULT gen_random_uuid(),
    employee_id  UUID         NOT NULL REFERENCES employees(id) ON DELETE CASCADE,
    category_id  UUID         NOT NULL REFERENCES document_categories(id) ON DELETE RESTRICT,

    -- Fichier
    file_name    VARCHAR(255) NOT NULL,
    file_path    VARCHAR(1000) NOT NULL,
    content_type VARCHAR(100) NOT NULL,
    file_size    BIGINT       NOT NULL CHECK (file_size > 0),

    -- Versioning
    version      INTEGER      NOT NULL DEFAULT 1 CHECK (version >= 1),
    is_active    BOOLEAN      NOT NULL DEFAULT TRUE,

    -- Métadonnées
    description  TEXT,
    metadata     JSONB,

    -- Audit
    uploaded_by  UUID         NOT NULL REFERENCES users(id),
    uploaded_at  TIMESTAMPTZ  NOT NULL DEFAULT NOW(),
    created_at   TIMESTAMPTZ  NOT NULL DEFAULT NOW(),
    updated_at   TIMESTAMPTZ  NOT NULL DEFAULT NOW()
);

CREATE INDEX idx_employee_documents_employee  ON employee_documents(employee_id);
CREATE INDEX idx_employee_documents_category  ON employee_documents(employee_id, category_id);
CREATE INDEX idx_employee_documents_active    ON employee_documents(employee_id, is_active);
CREATE INDEX idx_employee_documents_uploaded  ON employee_documents(uploaded_at DESC);

-- ============================================================
-- SEED : catégories initiales
-- ============================================================

INSERT INTO document_categories (code, label, description, requires_sensitive_role) VALUES
    ('CONTRACT',     'Contrat de travail',     'Contrat, avenant, lettre d''engagement',    FALSE),
    ('DIPLOMA',      'Diplôme',                'Diplômes et attestations scolaires',         FALSE),
    ('CV',           'Curriculum Vitae',        'CV du candidat / employé',                  FALSE),
    ('CNPS',         'Document CNPS',           'Immatriculation et attestations CNPS',       TRUE),
    ('CERTIFICATE',  'Certificat',              'Certificat de travail, de formation, etc.',  FALSE),
    ('SANCTION',     'Document disciplinaire',  'Avertissement, mise en demeure, PV',         TRUE),
    ('MEDICAL',      'Document médical',        'Résultats médicaux, attestation aptitude',   TRUE),
    ('ID_CARD',      'Pièce d''identité',       'CNI, passeport, titre de séjour',            FALSE),
    ('OTHER',        'Autre',                   'Document non catégorisé',                    FALSE);
