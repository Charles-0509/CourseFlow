package com.course.selection.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
@TableName("department")
public class Department {
    private Long id;

    @NotBlank(message = "院系名称不能为空")
    private String name;
}
