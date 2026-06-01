-- Fix: add missing updated_at column to certifications table
-- CertificationJpaEntity declares @UpdateTimestamp on updated_at but V9 omitted it.

ALTER TABLE certifications
    ADD COLUMN IF NOT EXISTS updated_at TIMESTAMPTZ NOT NULL DEFAULT NOW();
