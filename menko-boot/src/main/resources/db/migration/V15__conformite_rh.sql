-- V15 : Mise en conformité CDC RH
-- Module 1 — Personnel : niveau de qualification académique
ALTER TABLE employees
    ADD COLUMN IF NOT EXISTS qualification_level VARCHAR(20);

-- Module 2 — Compétences : les nouvelles valeurs THEORIQUE, SAVOIR_FAIRE, SAVOIR_ETRE, INITIATIVE
-- sont des valeurs d'enum Java stockées en VARCHAR → aucune contrainte DB à modifier

-- Module 3 — Évaluation : champs distincts pour remarques et recommandations
ALTER TABLE evaluations
    ADD COLUMN IF NOT EXISTS remarks TEXT,
    ADD COLUMN IF NOT EXISTS recommendations TEXT;

-- Module 4 — Stagiaires : 8 champs CDC manquants
ALTER TABLE internship_agreements
    ADD COLUMN IF NOT EXISTS residence_address TEXT,
    ADD COLUMN IF NOT EXISTS nationality       VARCHAR(100),
    ADD COLUMN IF NOT EXISTS date_of_birth     DATE,
    ADD COLUMN IF NOT EXISTS gender            VARCHAR(20),
    ADD COLUMN IF NOT EXISTS qualification     VARCHAR(255),
    ADD COLUMN IF NOT EXISTS contract_reference VARCHAR(100),
    ADD COLUMN IF NOT EXISTS stipend           NUMERIC(15, 2),
    ADD COLUMN IF NOT EXISTS observations      TEXT;
