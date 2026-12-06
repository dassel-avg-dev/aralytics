-- Demo class code (seed profile only). Seed V2/V9 run before migration V10 creates the
-- code column on a fresh database, so this cannot live in those files.
UPDATE class SET code = 'CS101-A' WHERE id = 1 AND (code IS NULL OR code = '');
