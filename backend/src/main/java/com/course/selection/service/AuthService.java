package com.course.selection.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.course.selection.dto.LoginRequest;
import com.course.selection.dto.LoginResponse;
import com.course.selection.entity.Student;
import com.course.selection.entity.SysUser;
import com.course.selection.entity.Teacher;
import com.course.selection.exception.BusinessException;
import com.course.selection.mapper.StudentMapper;
import com.course.selection.mapper.SysUserMapper;
import com.course.selection.mapper.TeacherMapper;
import com.course.selection.security.AuthUser;
import com.course.selection.security.JwtService;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class AuthService {
    private final SysUserMapper userMapper;
    private final StudentMapper studentMapper;
    private final TeacherMapper teacherMapper;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    public AuthService(SysUserMapper userMapper, StudentMapper studentMapper, TeacherMapper teacherMapper,
                       PasswordEncoder passwordEncoder, JwtService jwtService) {
        this.userMapper = userMapper;
        this.studentMapper = studentMapper;
        this.teacherMapper = teacherMapper;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
    }

    public LoginResponse login(LoginRequest request) {
        SysUser user = userMapper.selectOne(new LambdaQueryWrapper<SysUser>().eq(SysUser::getUsername, request.username()));
        if (user == null || !passwordEncoder.matches(request.password(), user.getPassword())) {
            throw new BusinessException("用户名或密码错误");
        }
        if (!"ENABLED".equals(user.getStatus())) {
            throw new BusinessException("账号已被禁用");
        }
        String role = resolveRole(user);
        Long profileId = null;
        String displayName = user.getUsername();
        if ("STUDENT".equals(role)) {
            Student student = studentMapper.findByUserId(user.getId());
            if (student != null) {
                profileId = student.getId();
                displayName = student.getName();
            }
        } else if ("TEACHER".equals(role)) {
            Teacher teacher = teacherMapper.findByUserId(user.getId());
            if (teacher != null) {
                profileId = teacher.getId();
                displayName = teacher.getName();
            }
        } else if ("ADMIN".equals(role)) {
            displayName = "系统管理员";
        }
        AuthUser authUser = new AuthUser(user.getId(), user.getUsername(), role, profileId, List.of("ROLE_" + role));
        return new LoginResponse(jwtService.createToken(authUser), user.getId(), user.getUsername(), role, profileId, displayName);
    }

    private String resolveRole(SysUser user) {
        String username = user.getUsername();
        if (username.matches("\\d{12}")) {
            return "STUDENT";
        }
        if (username.matches("\\d{5}")) {
            return "TEACHER";
        }
        if ("ADMIN".equals(user.getRole())) {
            return "ADMIN";
        }
        throw new BusinessException("账号格式不合法：学生账号为12位数字，教师账号为5位数字");
    }
}
