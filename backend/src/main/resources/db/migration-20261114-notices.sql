USE campus_exam;
CREATE TABLE IF NOT EXISTS platform_notice (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  title VARCHAR(160) NOT NULL, body TEXT NOT NULL, target VARCHAR(40) NOT NULL DEFAULT '备考总览',
  published_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
  INDEX idx_notice_published(published_at)
) ENGINE=InnoDB;
CREATE TABLE IF NOT EXISTS user_notice_read (
  user_id BIGINT NOT NULL, notice_id BIGINT NOT NULL, read_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY(user_id,notice_id), INDEX idx_notice_read_notice(notice_id)
) ENGINE=InnoDB;
