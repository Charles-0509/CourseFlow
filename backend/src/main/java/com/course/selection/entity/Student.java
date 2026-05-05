package com.course.selection.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
@TableName("student")
public class Student {
    private Long id;
    private Long userId;

    @NotBlank(message = "学号不能为空")
    private String studentNo;

    @NotBlank(message = "学生姓名不能为空")
    private String name;

    private String gender;

    @NotNull(message = "专业不能为空")
    private Long majorId;

    @NotBlank(message = "年级不能为空")
    private String grade;

    private String className;
}
