-- Class codes route the student join flow; keep them unique case-insensitively.
-- Keep the earliest code and null later duplicates (unique indexes allow multiple NULLs).
UPDATE class c
SET code = NULL
WHERE c.code IS NOT NULL
  AND EXISTS (SELECT 1 FROM class k WHERE lower(k.code) = lower(c.code) AND k.id < c.id);

CREATE UNIQUE INDEX uk_class_code_lower ON class (lower(code));
