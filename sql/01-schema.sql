-- 手动初始化脚本：创建数据库、建表（与 classpath db/schema.sql 内容一致）
CREATE DATABASE IF NOT EXISTS library_seat DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci;
USE library_seat;

CREATE TABLE IF NOT EXISTS `user` (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  student_no VARCHAR(20) NOT NULL COMMENT '学号/管理员账号',
  name VARCHAR(50) NOT NULL,
  password VARCHAR(100) NOT NULL COMMENT 'BCrypt',
  role VARCHAR(20) NOT NULL DEFAULT 'STUDENT' COMMENT 'STUDENT/ADMIN',
  credit_score INT NOT NULL DEFAULT 100,
  ban_until DATETIME NULL COMMENT '预约封禁截止时间',
  create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  UNIQUE KEY uk_student_no (student_no)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户';

CREATE TABLE IF NOT EXISTS area (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  name VARCHAR(50) NOT NULL,
  floor VARCHAR(20),
  open_start INT NOT NULL COMMENT '开放开始整点（含），如 8',
  open_end INT NOT NULL COMMENT '开放结束整点（不含），如 21',
  create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='区域';

CREATE TABLE IF NOT EXISTS seat (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  area_id BIGINT NOT NULL,
  seat_no VARCHAR(20) NOT NULL,
  status TINYINT NOT NULL DEFAULT 1 COMMENT '1可用 0停用',
  create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  UNIQUE KEY uk_area_seat (area_id, seat_no),
  KEY idx_area (area_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='座位';

CREATE TABLE IF NOT EXISTS reservation (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  user_id BIGINT NOT NULL,
  seat_id BIGINT NOT NULL,
  area_id BIGINT NOT NULL,
  reserve_date DATE NOT NULL,
  start_slot INT NOT NULL COMMENT '开始整点',
  end_slot INT NOT NULL COMMENT '结束整点（不含）',
  status VARCHAR(20) NOT NULL DEFAULT 'RESERVED' COMMENT 'RESERVED/SIGNED/CANCELLED/VIOLATED',
  checkin_code CHAR(6) NOT NULL,
  create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  update_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  sign_time DATETIME NULL,
  cancel_time DATETIME NULL,
  KEY idx_user_date (user_id, reserve_date),
  KEY idx_seat_date (seat_id, reserve_date),
  KEY idx_status_date (status, reserve_date),
  KEY idx_code (checkin_code),
  KEY idx_area_date (area_id, reserve_date)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='预约主表';

CREATE TABLE IF NOT EXISTS reservation_slot (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  reservation_id BIGINT NOT NULL,
  user_id BIGINT NOT NULL,
  seat_id BIGINT NOT NULL,
  reserve_date DATE NOT NULL,
  slot_index INT NOT NULL COMMENT '整点，如 9 表示 9:00-10:00',
  UNIQUE KEY uk_seat_date_slot (seat_id, reserve_date, slot_index),
  UNIQUE KEY uk_user_date_slot (user_id, reserve_date, slot_index),
  KEY idx_reservation (reservation_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='预约时段明细（防冲突核心）';

CREATE TABLE IF NOT EXISTS credit_log (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  user_id BIGINT NOT NULL,
  change_value INT NOT NULL,
  reason VARCHAR(100),
  create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  KEY idx_user_time (user_id, create_time)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='信用分变动日志';
