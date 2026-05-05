USE course_selection;

SET FOREIGN_KEY_CHECKS = 0;
DROP TABLE IF EXISTS course_selection;
DROP TABLE IF EXISTS course_offering;
DROP TABLE IF EXISTS course;
DROP TABLE IF EXISTS student;
DROP TABLE IF EXISTS teacher;
DROP TABLE IF EXISTS major;
DROP TABLE IF EXISTS department;
DROP TABLE IF EXISTS sys_user;
SET FOREIGN_KEY_CHECKS = 1;

CREATE TABLE sys_user (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  username VARCHAR(64) NOT NULL UNIQUE,
  password VARCHAR(255) NOT NULL,
  role VARCHAR(20) NOT NULL,
  status VARCHAR(20) NOT NULL DEFAULT 'ENABLED',
  created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  CONSTRAINT chk_user_role CHECK (role IN ('ADMIN', 'STUDENT', 'TEACHER')),
  CONSTRAINT chk_user_status CHECK (status IN ('ENABLED', 'DISABLED'))
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

CREATE TABLE department (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  name VARCHAR(80) NOT NULL UNIQUE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

CREATE TABLE major (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  department_id BIGINT NOT NULL,
  name VARCHAR(80) NOT NULL,
  CONSTRAINT uk_major_department_name UNIQUE (department_id, name),
  CONSTRAINT fk_major_department FOREIGN KEY (department_id) REFERENCES department(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

CREATE TABLE student (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  user_id BIGINT NOT NULL UNIQUE,
  student_no VARCHAR(32) NOT NULL UNIQUE,
  name VARCHAR(60) NOT NULL,
  gender VARCHAR(10),
  major_id BIGINT NOT NULL,
  grade VARCHAR(20) NOT NULL,
  class_name VARCHAR(40),
  CONSTRAINT fk_student_user FOREIGN KEY (user_id) REFERENCES sys_user(id),
  CONSTRAINT fk_student_major FOREIGN KEY (major_id) REFERENCES major(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

CREATE TABLE teacher (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  user_id BIGINT NOT NULL UNIQUE,
  teacher_no VARCHAR(32) NOT NULL UNIQUE,
  name VARCHAR(60) NOT NULL,
  gender VARCHAR(10),
  title VARCHAR(40),
  department_id BIGINT NOT NULL,
  CONSTRAINT fk_teacher_user FOREIGN KEY (user_id) REFERENCES sys_user(id),
  CONSTRAINT fk_teacher_department FOREIGN KEY (department_id) REFERENCES department(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

CREATE TABLE course (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  course_code VARCHAR(32) NOT NULL UNIQUE,
  name VARCHAR(100) NOT NULL,
  credit DECIMAL(3,1) NOT NULL,
  course_type VARCHAR(30) NOT NULL,
  description VARCHAR(500),
  CONSTRAINT chk_course_credit CHECK (credit > 0)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

CREATE TABLE course_offering (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  course_id BIGINT NOT NULL,
  teacher_id BIGINT NOT NULL,
  semester VARCHAR(30) NOT NULL,
  capacity INT NOT NULL,
  selected_count INT NOT NULL DEFAULT 0,
  class_time VARCHAR(80),
  location VARCHAR(80),
  status VARCHAR(20) NOT NULL DEFAULT 'OPEN',
  CONSTRAINT fk_offering_course FOREIGN KEY (course_id) REFERENCES course(id),
  CONSTRAINT fk_offering_teacher FOREIGN KEY (teacher_id) REFERENCES teacher(id),
  CONSTRAINT uk_offering UNIQUE (course_id, teacher_id, semester, class_time),
  CONSTRAINT chk_offering_capacity CHECK (capacity > 0),
  CONSTRAINT chk_offering_selected CHECK (selected_count >= 0 AND selected_count <= capacity),
  CONSTRAINT chk_offering_status CHECK (status IN ('OPEN', 'CLOSED'))
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

CREATE TABLE course_selection (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  student_id BIGINT NOT NULL,
  offering_id BIGINT NOT NULL,
  status VARCHAR(20) NOT NULL DEFAULT 'SELECTED',
  score DECIMAL(5,2),
  selected_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  CONSTRAINT uk_student_offering UNIQUE (student_id, offering_id),
  CONSTRAINT fk_selection_student FOREIGN KEY (student_id) REFERENCES student(id),
  CONSTRAINT fk_selection_offering FOREIGN KEY (offering_id) REFERENCES course_offering(id),
  CONSTRAINT chk_selection_status CHECK (status IN ('SELECTED', 'DROPPED')),
  CONSTRAINT chk_selection_score CHECK (score IS NULL OR (score >= 0 AND score <= 100))
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

CREATE INDEX idx_offering_semester ON course_offering(semester);
CREATE INDEX idx_selection_student ON course_selection(student_id);
CREATE INDEX idx_selection_offering ON course_selection(offering_id);
