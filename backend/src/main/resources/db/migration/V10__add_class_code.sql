-- Add class code for student join flow.
ALTER TABLE class ADD COLUMN IF NOT EXISTS code VARCHAR(32);
UPDATE class SET code = 'CS101-A' WHERE id = 1 AND (code IS NULL OR code = '');