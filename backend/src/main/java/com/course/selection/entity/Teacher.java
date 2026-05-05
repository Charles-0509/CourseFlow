package com.course.selection.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
@TableName("teacher")
public class Teacher {
    private Long id;
    private Long userId;

    @NotBlank(message = "工号不能为空")
    private String teacherNo;

    @NotBlank(message = "教师姓名不能为空")
    private String name;

    private String gender;
    private String title;

    @NotNull(message = "所属院系不能为空")
    private Long departmentId;
}
