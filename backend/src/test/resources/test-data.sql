INSERT INTO sys_user (id, username, password, role, status) VALUES
  (1, 'admin', '{noop}admin123', 'ADMIN', 'ENABLED'),
  (2, '202400101001', '{noop}Sztu@101001', 'STUDENT', 'ENABLED'),
  (3, '202400101002', '{noop}Sztu@101002', 'STUDENT', 'ENABLED'),
  (4, '00001', '{noop}Sztu@000001', 'TEACHER', 'ENABLED');

INSERT INTO department (id, name) VALUES (1, '中德智能制造学院');
INSERT INTO major (id, department_id, name) VALUES (1, 1, '智能制造工程');

INSERT INTO student (id, user_id, student_no, name, gender, major_id, grade, class_name) VALUES
  (1, 2, '202400101001', '学生001', '男', 1, '2024', '中德智能制造2401'),
  (2, 3, '202400101002', '学生002', '女', 1, '2024', '中德智能制造2401');

INSERT INTO teacher (id, user_id, teacher_no, name, gender, title, department_id) VALUES
  (1, 4, '00001', '老师01', '女', '副教授', 1);

INSERT INTO course (id, course_code, name, credit, course_type, description) VALUES
  (1, 'CS301', '数据库系统原理', 3.0, '专业必修', '数据库课程'),
  (2, 'CS205', 'Java Web 开发', 2.5, '专业选修', 'Web 课程'),
  (3, 'CS330', '操作系统', 3.5, '专业必修', 'OS 课程');

INSERT INTO course_offering (id, course_id, teacher_id, semester, capacity, selected_count, class_time, location, status) VALUES
  (1, 1, 1, '2025-2026-2', 2, 1, '周一 1-2 节', 'A101', 'OPEN'),
  (2, 2, 1, '2025-2026-2', 1, 1, '周三 3-4 节', 'B302', 'OPEN'),
  (3, 3, 1, '2025-2026-2', 3, 0, '周五 1-2 节', 'A204', 'OPEN');

INSERT INTO course_selection (id, student_id, offering_id, status, score, selected_at) VALUES
  (1, 1, 1, 'SELECTED', NULL, '2026-05-01 09:00:00'),
  (2, 2, 2, 'SELECTED', 88.50, '2026-05-01 09:20:00');
