-- Add RESIGNATION value to career_change_type enum
ALTER TYPE career_change_type ADD VALUE IF NOT EXISTS 'RESIGNATION';
