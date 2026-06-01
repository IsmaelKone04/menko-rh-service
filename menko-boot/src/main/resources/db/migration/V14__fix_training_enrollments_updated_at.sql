-- Fix: add missing updated_at column to training_enrollments table
-- TrainingEnrollmentJpaEntity declares @UpdateTimestamp on updated_at but V9 omitted it.

ALTER TABLE training_enrollments
    ADD COLUMN IF NOT EXISTS updated_at TIMESTAMPTZ NOT NULL DEFAULT NOW();
