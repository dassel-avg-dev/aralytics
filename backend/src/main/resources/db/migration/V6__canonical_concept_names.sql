-- Canonicalize concept names to lowercase, merge case duplicates into the oldest id,
-- then enforce case-insensitive uniqueness.
UPDATE concept SET name = lower(name);

CREATE TEMP TABLE concept_merge AS
SELECT c.id AS duplicate_id,
       (SELECT MIN(k.id) FROM concept k WHERE k.name = c.name) AS keeper_id
FROM concept c;

DELETE FROM question_concept qc
USING concept_merge m
WHERE qc.conceptId = m.duplicate_id AND m.duplicate_id <> m.keeper_id
  AND EXISTS (SELECT 1 FROM question_concept keep
              WHERE keep.questionId = qc.questionId AND keep.conceptId = m.keeper_id);
UPDATE question_concept qc
SET conceptId = m.keeper_id
FROM concept_merge m
WHERE qc.conceptId = m.duplicate_id AND m.duplicate_id <> m.keeper_id;

DELETE FROM feedback_concept fc
USING concept_merge m
WHERE fc.conceptId = m.duplicate_id AND m.duplicate_id <> m.keeper_id
  AND EXISTS (SELECT 1 FROM feedback_concept keep
              WHERE keep.feedbackId = fc.feedbackId AND keep.conceptId = m.keeper_id);
UPDATE feedback_concept fc
SET conceptId = m.keeper_id
FROM concept_merge m
WHERE fc.conceptId = m.duplicate_id AND m.duplicate_id <> m.keeper_id;

DELETE FROM progress_record pr
USING concept_merge m
WHERE pr.conceptId = m.duplicate_id AND m.duplicate_id <> m.keeper_id
  AND EXISTS (SELECT 1 FROM progress_record keep
              WHERE keep.studentId = pr.studentId AND keep.conceptId = m.keeper_id);
UPDATE progress_record pr
SET conceptId = m.keeper_id
FROM concept_merge m
WHERE pr.conceptId = m.duplicate_id AND m.duplicate_id <> m.keeper_id;

DELETE FROM concept c
USING concept_merge m
WHERE c.id = m.duplicate_id AND m.duplicate_id <> m.keeper_id;

DROP TABLE concept_merge;

CREATE UNIQUE INDEX uk_concept_name_lower ON concept (lower(name));
