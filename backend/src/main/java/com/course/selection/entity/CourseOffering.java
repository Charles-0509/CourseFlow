package com.course.selection.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
@TableName("course_offering")
public class CourseOffering {
    private Long id;

    @NotNull(message = "课程不能为空")
    private Long courseId;

    @NotNull(message = "授课教师不能为空")
    private Long teacherId;

    @NotBlank(message = "学期不能为空")
    private String semester;

    @Min(value = 1, message = "容量至少为 1")
    private Integer capacity;

    private Integer selectedCount;
    private String classTime;
    private String location;
    private String status;
}
