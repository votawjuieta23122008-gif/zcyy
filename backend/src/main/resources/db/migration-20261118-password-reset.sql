USE campus_exam;

SET @add_recovery_email = IF(
  EXISTS(SELECT 1 FROM information_schema.columns WHERE table_schema = 'campus_exam' AND table_name = 'sys_user' AND column_name = 'recovery_email'),
  'SELECT 1',
  'ALTER TABLE sys_user ADD COLUMN recovery_email VARCHAR(190) NULL'
);
PREPARE migration_stmt FROM @add_recovery_email;
EXECUTE migration_stmt;
DEALLOCATE PREPARE migration_stmt;

SET @add_token_version = IF(
  EXISTS(SELECT 1 FROM information_schema.columns WHERE table_schema = 'campus_exam' AND table_name = 'sys_user' AND column_name = 'token_version'),
  'SELECT 1',
  'ALTER TABLE sys_user ADD COLUMN token_version INT NOT NULL DEFAULT 0'
);
PREPARE migration_stmt FROM @add_token_version;
EXECUTE migration_stmt;
DEALLOCATE PREPARE migration_stmt;
