-- Teacher-issued keys exist before the student registers, so they cannot require a user.
ALTER TABLE activation_key DROP CONSTRAINT fk_activation_key_user;
ALTER TABLE activation_key ALTER COLUMN userId DROP NOT NULL;
