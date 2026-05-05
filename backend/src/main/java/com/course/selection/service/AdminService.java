package com.course.selection.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.course.selection.dto.StudentCreateRequest;
import com.course.selection.dto.TeacherCreateRequest;
import com.course.selection.entity.Student;
import com.course.selection.entity.SysUser;
import com.course.selection.entity.Teacher;
import com.course.selection.exception.BusinessException;
import com.course.selection.mapper.StudentMapper;
import com.course.selection.mapper.SysUserMapper;
import com.course.selection.mapper.TeacherMapper;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AdminService {
    private final SysUserMapper userMapper;
    private final StudentMapper studentMapper;
    private final TeacherMapper teacherMapper;
    private final PasswordEncoder passwordEncoder;

    public AdminService(SysUserMapper userMapper, StudentMapper studentMapper, TeacherMapper teacherMapper, PasswordEncoder passwordEncoder) {
        this.userMapper = userMapper;
        this.studentMapper = studentMapper;
        this.teacherMapper = teacherMapper;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional
    public Student createStudent(StudentCreateRequest request) {
        validateStudentAccount(request.username(), request.studentNo());
        ensureUsernameAvailable(request.username());
        SysUser user = newUser(request.username(), passwordOrDefault(request.username(), request.password()), "STUDENT");
        userMapper.insert(user);
        Student student = new Student();
        student.setUserId(user.getId());
        student.setStudentNo(request.studentNo());
        student.setName(request.name());
        student.setGender(request.gender());
        student.setMajorId(request.majorId());
        student.setGrade(request.grade());
        student.setClassName(request.className());
        studentMapper.insert(student);
        return student;
    }

    @Transactional
    public Teacher createTeacher(TeacherCreateRequest request) {
        validateTeacherAccount(request.username(), request.teacherNo());
        ensureUsernameAvailable(request.username());
        SysUser user = newUser(request.username(), passwordOrDefault(request.username(), request.password()), "TEACHER");
        userMapper.insert(user);
        Teacher teacher = new Teacher();
        teacher.setUserId(user.getId());
        teacher.setTeacherNo(request.teacherNo());
        teacher.setName(request.name());
        teacher.setGender(request.gender());
        teacher.setTitle(request.title());
        teacher.setDepartmentId(request.departmentId());
        teacherMapper.insert(teacher);
        return teacher;
    }

    private SysUser newUser(String username, String password, String role) {
        SysUser user = new SysUser();
        user.setUsername(username);
        user.setPassword(passwordEncoder.encode(password));
        user.setRole(role);
        user.setStatus("ENABLED");
        return user;
    }

    private void ensureUsernameAvailable(String username) {
        Long count = userMapper.selectCount(new LambdaQueryWrapper<SysUser>().eq(SysUser::getUsername, username));
        if (count > 0) {
            throw new BusinessException("用户名已存在");
        }
    }

    private void validateStudentAccount(String username, String studentNo) {
        if (!username.matches("\\d{12}")) {
            throw new BusinessException("学生账号必须为12位数字");
        }
        if (!username.equals(studentNo)) {
            throw new BusinessException("学生学号必须与登录账号一致");
        }
    }

    private void validateTeacherAccount(String username, String teacherNo) {
        if (!username.matches("\\d{5}")) {
            throw new BusinessException("教师账号必须为5位数字");
        }
        if (!username.equals(teacherNo)) {
            throw new BusinessException("教师工号必须与登录账号一致");
        }
    }

    private String passwordOrDefault(String username, String password) {
        if (password != null && !password.isBlank()) {
            return password;
        }
        String normalized = username.length() == 5 ? "0" + username : username;
        String suffix = normalized.length() < 6 ? normalized : normalized.substring(normalized.length() - 6);
        return "Sztu@" + suffix;
    }
}
