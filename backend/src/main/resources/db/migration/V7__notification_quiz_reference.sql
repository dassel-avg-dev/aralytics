ALTER TABLE notification ADD COLUMN quizId BIGINT NULL;
CREATE INDEX idx_notification_quiz ON notification (quizId);
CREATE UNIQUE INDEX uk_notification_quiz_user ON notification (quizId, userId) WHERE quizId IS NOT NULL;
