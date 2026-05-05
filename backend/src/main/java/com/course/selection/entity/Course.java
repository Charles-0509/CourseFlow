package com.course.selection.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.math.BigDecimal;

@Data
@TableName("course")
public class Course {
    private Long id;

    @NotBlank(message = "课程编号不能为空")
    private String courseCode;

    @NotBlank(message = "课程名称不能为空")
    private String name;

    @NotNull(message = "学分不能为空")
    @DecimalMin(value = "0.5", message = "学分必须大于 0")
    private BigDecimal credit;

    @NotBlank(message = "课程类型不能为空")
    private String courseType;

    private String description;
}
