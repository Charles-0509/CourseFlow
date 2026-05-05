SET REFERENTIAL_INTEGRITY FALSE;
DROP TABLE IF EXISTS course_selection;
DROP TABLE IF EXISTS course_offering;
DROP TABLE IF EXISTS course;
DROP TABLE IF EXISTS student;
DROP TABLE IF EXISTS teacher;
DROP TABLE IF EXISTS major;
DROP TABLE IF EXISTS department;
DROP TABLE IF EXISTS sys_user;
SET REFERENTIAL_INTEGRITY TRUE;

CREATE TABLE sys_user (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  username VARCHAR(64) NOT NULL UNIQUE,
  password VARCHAR(255) NOT NULL,
  role VARCHAR(20) NOT NULL,
  status VARCHAR(20) NOT NULL DEFAULT 'ENABLED',
  created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE department (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  name VARCHAR(80) NOT NULL UNIQUE
);

CREATE TABLE major (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  department_id BIGINT NOT NULL,
  name VARCHAR(80) NOT NULL,
  CONSTRAINT uk_major_department_name UNIQUE (department_id, name),
  CONSTRAINT fk_major_department FOREIGN KEY (department_id) REFERENCES department(id)
);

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
);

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
);

CREATE TABLE course (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  course_code VARCHAR(32) NOT NULL UNIQUE,
  name VARCHAR(100) NOT NULL,
  credit DECIMAL(3,1) NOT NULL,
  course_type VARCHAR(30) NOT NULL,
  description VARCHAR(500)
);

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
  CONSTRAINT fk_offering_teacher FOREIGN KEY (teacher_id) REFERENCES teacher(id)
);

CREATE TABLE course_selection (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  student_id BIGINT NOT NULL,
  offering_id BIGINT NOT NULL,
  status VARCHAR(20) NOT NULL DEFAULT 'SELECTED',
  score DECIMAL(5,2),
  selected_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  CONSTRAINT uk_student_offering UNIQUE (student_id, offering_id),
  CONSTRAINT fk_selection_student FOREIGN KEY (student_id) REFERENCES student(id),
  CONSTRAINT fk_selection_offering FOREIGN KEY (offering_id) REFERENCES course_offering(id)
);
