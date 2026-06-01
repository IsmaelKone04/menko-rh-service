-- V10: Recrutement & Stagiaires
-- Phase 6: job_postings, candidates, interviews, interview_feedbacks,
--           internship_agreements, internship_evaluations

-- ============================================================
-- RECRUTEMENT
-- ============================================================

CREATE TABLE job_postings (
    id                  UUID        PRIMARY KEY DEFAULT gen_random_uuid(),
    filiale_id          UUID        NOT NULL REFERENCES filiales(id),
    department_id       UUID        REFERENCES departments(id),
    position_id         UUID        REFERENCES positions(id),
    title               VARCHAR(200) NOT NULL,
    description         TEXT,
    requirements        TEXT,
    contract_type       VARCHAR(30)  NOT NULL,
    status              VARCHAR(30)  NOT NULL DEFAULT 'DRAFT',
    published_at        TIMESTAMPTZ,
    closed_at           TIMESTAMPTZ,
    created_by          UUID        NOT NULL REFERENCES users(id),
    created_at          TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    updated_at          TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    CONSTRAINT chk_job_posting_contract_type CHECK (
        contract_type IN ('CDI','CDD','STAGE','CONSULTANT','FREELANCE')
    ),
    CONSTRAINT chk_job_posting_status CHECK (
        status IN ('DRAFT','PUBLISHED','CLOSED','CANCELLED')
    )
);

CREATE TABLE candidates (
    id              UUID         PRIMARY KEY DEFAULT gen_random_uuid(),
    job_posting_id  UUID         REFERENCES job_postings(id),
    filiale_id      UUID         NOT NULL REFERENCES filiales(id),
    first_name      VARCHAR(100) NOT NULL,
    last_name       VARCHAR(100) NOT NULL,
    email           VARCHAR(255) NOT NULL,
    phone           VARCHAR(30),
    cv_path         VARCHAR(500),
    source          VARCHAR(30)  NOT NULL DEFAULT 'SPONTANEOUS',
    status          VARCHAR(30)  NOT NULL DEFAULT 'APPLIED',
    score           INTEGER      CHECK (score IS NULL OR (score >= 0 AND score <= 100)),
    notes           TEXT,
    in_talent_pool  BOOLEAN      NOT NULL DEFAULT FALSE,
    created_at      TIMESTAMPTZ  NOT NULL DEFAULT NOW(),
    updated_at      TIMESTAMPTZ  NOT NULL DEFAULT NOW(),
    CONSTRAINT chk_candidate_source CHECK (
        source IN ('LINKEDIN','INDEED','SPONTANEOUS','REFERRAL','JOBBOARD','INTERNAL','OTHER')
    ),
    CONSTRAINT chk_candidate_status CHECK (
        status IN ('SOURCED','APPLIED','PHONE_SCREEN','INTERVIEW','TECHNICAL_TEST','OFFER','HIRED','REJECTED','WITHDRAWN')
    )
);

CREATE TABLE interviews (
    id              UUID        PRIMARY KEY DEFAULT gen_random_uuid(),
    candidate_id    UUID        NOT NULL REFERENCES candidates(id),
    filiale_id      UUID        NOT NULL REFERENCES filiales(id),
    interviewer_id  UUID        NOT NULL REFERENCES users(id),
    scheduled_at    TIMESTAMPTZ NOT NULL,
    type            VARCHAR(30)  NOT NULL,
    status          VARCHAR(30)  NOT NULL DEFAULT 'SCHEDULED',
    location        VARCHAR(200),
    notes           TEXT,
    created_at      TIMESTAMPTZ  NOT NULL DEFAULT NOW(),
    updated_at      TIMESTAMPTZ  NOT NULL DEFAULT NOW(),
    CONSTRAINT chk_interview_type CHECK (
        type IN ('PHONE','VIDEO','IN_PERSON','TECHNICAL','HR')
    ),
    CONSTRAINT chk_interview_status CHECK (
        status IN ('SCHEDULED','COMPLETED','CANCELLED','NO_SHOW')
    )
);

CREATE TABLE interview_feedbacks (
    id              UUID        PRIMARY KEY DEFAULT gen_random_uuid(),
    interview_id    UUID        NOT NULL REFERENCES interviews(id),
    interviewer_id  UUID        NOT NULL REFERENCES users(id),
    rating          INTEGER     NOT NULL CHECK (rating BETWEEN 1 AND 5),
    strengths       TEXT,
    weaknesses      TEXT,
    recommendation  VARCHAR(20) NOT NULL,
    notes           TEXT,
    created_at      TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    CONSTRAINT chk_feedback_recommendation CHECK (
        recommendation IN ('HIRE','REJECT','HOLD')
    ),
    UNIQUE (interview_id, interviewer_id)
);

-- ============================================================
-- STAGIAIRES
-- ============================================================

CREATE TABLE internship_agreements (
    id                      UUID         PRIMARY KEY DEFAULT gen_random_uuid(),
    filiale_id              UUID         NOT NULL REFERENCES filiales(id),
    department_id           UUID         REFERENCES departments(id),
    student_first_name      VARCHAR(100) NOT NULL,
    student_last_name       VARCHAR(100) NOT NULL,
    student_email           VARCHAR(255),
    student_phone           VARCHAR(30),
    school                  VARCHAR(200) NOT NULL,
    school_tutor            VARCHAR(200),
    company_tutor_id        UUID         REFERENCES users(id),
    subject                 VARCHAR(500) NOT NULL,
    start_date              DATE         NOT NULL,
    end_date                DATE         NOT NULL,
    status                  VARCHAR(30)  NOT NULL DEFAULT 'PENDING',
    converted_employee_id   UUID         REFERENCES employees(id),
    created_by              UUID         NOT NULL REFERENCES users(id),
    created_at              TIMESTAMPTZ  NOT NULL DEFAULT NOW(),
    updated_at              TIMESTAMPTZ  NOT NULL DEFAULT NOW(),
    CONSTRAINT chk_internship_status CHECK (
        status IN ('PENDING','ACTIVE','COMPLETED','CANCELLED')
    ),
    CONSTRAINT chk_internship_dates CHECK (end_date > start_date)
);

CREATE TABLE internship_evaluations (
    id                  UUID        PRIMARY KEY DEFAULT gen_random_uuid(),
    internship_id       UUID        NOT NULL REFERENCES internship_agreements(id),
    evaluator_id        UUID        NOT NULL REFERENCES users(id),
    evaluation_date     DATE        NOT NULL,
    technical_rating    INTEGER     NOT NULL CHECK (technical_rating BETWEEN 1 AND 5),
    professional_rating INTEGER     NOT NULL CHECK (professional_rating BETWEEN 1 AND 5),
    overall_rating      INTEGER     NOT NULL CHECK (overall_rating BETWEEN 1 AND 5),
    strengths           TEXT,
    improvements        TEXT,
    comments            TEXT,
    recommendation      VARCHAR(30) NOT NULL DEFAULT 'STANDARD',
    created_at          TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    CONSTRAINT chk_internship_eval_recommendation CHECK (
        recommendation IN ('HIRE','GOOD_REFERENCE','STANDARD','NOT_RECOMMENDED')
    )
);

-- ============================================================
-- INDEX
-- ============================================================

CREATE INDEX idx_job_postings_filiale    ON job_postings(filiale_id);
CREATE INDEX idx_job_postings_status     ON job_postings(status);
CREATE INDEX idx_job_postings_department ON job_postings(department_id);

CREATE INDEX idx_candidates_filiale      ON candidates(filiale_id);
CREATE INDEX idx_candidates_job_posting  ON candidates(job_posting_id);
CREATE INDEX idx_candidates_status       ON candidates(status);
CREATE INDEX idx_candidates_email        ON candidates(email);
CREATE INDEX idx_candidates_talent_pool  ON candidates(in_talent_pool) WHERE in_talent_pool = TRUE;

CREATE INDEX idx_interviews_candidate    ON interviews(candidate_id);
CREATE INDEX idx_interviews_interviewer  ON interviews(interviewer_id);
CREATE INDEX idx_interviews_scheduled    ON interviews(scheduled_at);

CREATE INDEX idx_interview_feedbacks_interview ON interview_feedbacks(interview_id);

CREATE INDEX idx_internships_filiale     ON internship_agreements(filiale_id);
CREATE INDEX idx_internships_status      ON internship_agreements(status);
CREATE INDEX idx_internships_tutor       ON internship_agreements(company_tutor_id);
CREATE INDEX idx_internships_dates       ON internship_agreements(start_date, end_date);

CREATE INDEX idx_internship_evals        ON internship_evaluations(internship_id);
