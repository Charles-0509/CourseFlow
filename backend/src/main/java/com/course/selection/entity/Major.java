package com.course.selection.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
@TableName("major")
public class Major {
    private Long id;

    @NotNull(message = "所属院系不能为空")
    private Long departmentId;

    @NotBlank(message = "专业名称不能为空")
    private String name;
}
