CREATE DATABASE IF NOT EXISTS campus_exam CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci;
USE campus_exam;

CREATE TABLE IF NOT EXISTS sys_user (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  email VARCHAR(190) NOT NULL UNIQUE,
  password_hash VARCHAR(100) NOT NULL,
  display_name VARCHAR(80) NOT NULL,
  phone VARCHAR(24), school VARCHAR(120), major VARCHAR(100), recovery_email VARCHAR(190),
  role VARCHAR(24) NOT NULL DEFAULT 'STUDENT',
  token_version INT NOT NULL DEFAULT 0,
  exam_target VARCHAR(160), target_area VARCHAR(120), target_date DATE, daily_goal VARCHAR(30) DEFAULT '3 小时',
  enabled TINYINT NOT NULL DEFAULT 1,
  created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
  updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  INDEX idx_user_role(role)
) ENGINE=InnoDB;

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

CREATE TABLE IF NOT EXISTS question_category (
  id BIGINT PRIMARY KEY AUTO_INCREMENT, name VARCHAR(80) NOT NULL, parent_id BIGINT NULL,
  subject VARCHAR(32) NOT NULL DEFAULT '行测', sort_order INT NOT NULL DEFAULT 0,
  INDEX idx_category_subject(subject)
) ENGINE=InnoDB;
CREATE TABLE IF NOT EXISTS question (
  id BIGINT PRIMARY KEY AUTO_INCREMENT, category_id BIGINT NOT NULL,
  stem TEXT NOT NULL, option_a TEXT NOT NULL, option_b TEXT NOT NULL, option_c TEXT NOT NULL, option_d TEXT NOT NULL,
  answer CHAR(1) NOT NULL, explanation TEXT, difficulty TINYINT NOT NULL DEFAULT 2,
  source VARCHAR(160), status VARCHAR(20) NOT NULL DEFAULT 'PUBLISHED', created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
  INDEX idx_question_category(category_id), INDEX idx_question_status(status)
) ENGINE=InnoDB;
CREATE TABLE IF NOT EXISTS paper (
  id BIGINT PRIMARY KEY AUTO_INCREMENT, title VARCHAR(200) NOT NULL, exam_type VARCHAR(80), exam_year SMALLINT,
  region VARCHAR(80), question_count INT NOT NULL DEFAULT 0, duration_minutes INT NOT NULL DEFAULT 120,
  status VARCHAR(20) NOT NULL DEFAULT 'PUBLISHED', created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB;
CREATE TABLE IF NOT EXISTS paper_question (
  paper_id BIGINT NOT NULL, question_id BIGINT NOT NULL, sort_order INT NOT NULL DEFAULT 0,
  PRIMARY KEY(paper_id,question_id), INDEX idx_paper_question_order(paper_id,sort_order)
) ENGINE=InnoDB;
CREATE TABLE IF NOT EXISTS practice_session (
  id BIGINT PRIMARY KEY AUTO_INCREMENT, user_id BIGINT NOT NULL, category_id BIGINT NULL, paper_id BIGINT NULL,
  mode VARCHAR(24) NOT NULL DEFAULT 'PRACTICE', total_count INT NOT NULL DEFAULT 0, correct_count INT NOT NULL DEFAULT 0,
  started_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP, finished_at TIMESTAMP NULL,
  INDEX idx_session_user(user_id,started_at)
) ENGINE=InnoDB;
CREATE TABLE IF NOT EXISTS practice_answer (
  id BIGINT PRIMARY KEY AUTO_INCREMENT, session_id BIGINT NOT NULL, user_id BIGINT NOT NULL, question_id BIGINT NOT NULL,
  selected_answer CHAR(1), is_correct TINYINT NOT NULL DEFAULT 0, answered_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
  UNIQUE KEY uk_session_question(session_id,question_id), INDEX idx_answer_user(user_id,answered_at), INDEX idx_answer_wrong(user_id,is_correct)
) ENGINE=InnoDB;
CREATE TABLE IF NOT EXISTS user_question_mark (
  user_id BIGINT NOT NULL, question_id BIGINT NOT NULL, mark_type VARCHAR(20) NOT NULL,
  created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP, PRIMARY KEY(user_id,question_id,mark_type)
) ENGINE=InnoDB;
CREATE TABLE IF NOT EXISTS study_plan (
  id BIGINT PRIMARY KEY AUTO_INCREMENT, user_id BIGINT NOT NULL, title VARCHAR(160) NOT NULL,
  start_date DATE, target_date DATE, daily_goal_minutes INT NOT NULL DEFAULT 180, status VARCHAR(20) NOT NULL DEFAULT 'ACTIVE',
  created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP, INDEX idx_plan_user(user_id,status)
) ENGINE=InnoDB;
CREATE TABLE IF NOT EXISTS plan_task (
  id BIGINT PRIMARY KEY AUTO_INCREMENT, plan_id BIGINT NOT NULL, user_id BIGINT NOT NULL, title VARCHAR(160) NOT NULL,
  subject VARCHAR(40), task_date DATE NOT NULL, estimated_minutes INT NOT NULL DEFAULT 30, completed TINYINT NOT NULL DEFAULT 0,
  completed_at TIMESTAMP NULL, sort_order INT NOT NULL DEFAULT 0, INDEX idx_task_user_date(user_id,task_date)
) ENGINE=InnoDB;
CREATE TABLE IF NOT EXISTS study_record (
  id BIGINT PRIMARY KEY AUTO_INCREMENT, user_id BIGINT NOT NULL, record_date DATE NOT NULL,
  duration_minutes INT NOT NULL DEFAULT 0, question_count INT NOT NULL DEFAULT 0, correct_count INT NOT NULL DEFAULT 0,
  record_type VARCHAR(40), created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
  INDEX idx_record_user_date(user_id,record_date)
) ENGINE=InnoDB;
CREATE TABLE IF NOT EXISTS learning_resource (
  id BIGINT PRIMARY KEY AUTO_INCREMENT, title VARCHAR(200) NOT NULL, description TEXT,
  resource_type VARCHAR(24) NOT NULL, subject VARCHAR(40), file_url VARCHAR(500), cover_url VARCHAR(500),
  author_id BIGINT, status VARCHAR(20) NOT NULL DEFAULT 'PUBLISHED', created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
  INDEX idx_resource_type_status(resource_type,status)
) ENGINE=InnoDB;
CREATE TABLE IF NOT EXISTS resource_favorite (
  user_id BIGINT NOT NULL, resource_id BIGINT NOT NULL, created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY(user_id,resource_id)
) ENGINE=InnoDB;
CREATE TABLE IF NOT EXISTS community_post (
  id BIGINT PRIMARY KEY AUTO_INCREMENT, user_id BIGINT NOT NULL, title VARCHAR(200) NOT NULL, body TEXT NOT NULL,
  category VARCHAR(60) NOT NULL, status VARCHAR(20) NOT NULL DEFAULT 'PENDING', view_count INT NOT NULL DEFAULT 0,
  created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP, updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  INDEX idx_post_status_time(status,created_at), INDEX idx_post_category(category)
) ENGINE=InnoDB;
CREATE TABLE IF NOT EXISTS community_reply (
  id BIGINT PRIMARY KEY AUTO_INCREMENT, post_id BIGINT NOT NULL, user_id BIGINT NOT NULL,
  body TEXT NOT NULL, status VARCHAR(20) NOT NULL DEFAULT 'PUBLISHED', created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
  INDEX idx_reply_post(post_id,created_at)
) ENGINE=InnoDB;
CREATE TABLE IF NOT EXISTS ai_conversation (
  id BIGINT PRIMARY KEY AUTO_INCREMENT, user_id BIGINT NOT NULL, title VARCHAR(160), created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
  INDEX idx_ai_user(user_id,created_at)
) ENGINE=InnoDB;
CREATE TABLE IF NOT EXISTS ai_message (
  id BIGINT PRIMARY KEY AUTO_INCREMENT, conversation_id BIGINT NOT NULL, role VARCHAR(20) NOT NULL, content TEXT NOT NULL,
  created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP, INDEX idx_ai_message_conversation(conversation_id,created_at)
) ENGINE=InnoDB;
CREATE TABLE IF NOT EXISTS audit_log (
  id BIGINT PRIMARY KEY AUTO_INCREMENT, user_id BIGINT NULL, action VARCHAR(100) NOT NULL,
  resource_type VARCHAR(80), resource_id BIGINT, detail VARCHAR(500), created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
  INDEX idx_audit_time(created_at)
) ENGINE=InnoDB;
