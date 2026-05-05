package com.course.selection.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record StudentCreateRequest(
        @NotBlank(message = "用户名不能为空") String username,
        String password,
        @NotBlank(message = "学号不能为空") String studentNo,
        @NotBlank(message = "学生姓名不能为空") String name,
        String gender,
        @NotNull(message = "专业不能为空") Long majorId,
        @NotBlank(message = "年级不能为空") String grade,
        String className
) {
}
