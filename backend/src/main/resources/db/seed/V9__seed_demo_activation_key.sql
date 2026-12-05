-- Demo activation keys (seed profile only). Kept out of V2 because V2 runs before V3 creates activation_key.
INSERT INTO activation_key (id, accessKey, schoolId, role, userId, expiresAt)
VALUES
  (1, 'KEY-8821-PY', 1, 'STUDENT', NULL, now() + interval '365 days'),
  (2, 'FAC-2025-DEPED', 1, 'TEACHER', NULL, now() + interval '365 days')
ON CONFLICT DO NOTHING;

SELECT setval(pg_get_serial_sequence('activation_key', 'id'), 100, false);