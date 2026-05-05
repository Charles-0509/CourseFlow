package com.course.selection.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record TeacherCreateRequest(
        @NotBlank(message = "用户名不能为空") String username,
        String password,
        @NotBlank(message = "工号不能为空") String teacherNo,
        @NotBlank(message = "教师姓名不能为空") String name,
        String gender,
        String title,
        @NotNull(message = "院系不能为空") Long departmentId
) {
}
