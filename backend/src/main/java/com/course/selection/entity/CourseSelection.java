package com.course.selection.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@TableName("course_selection")
public class CourseSelection {
    private Long id;
    private Long studentId;
    private Long offeringId;
    private String status;
    private BigDecimal score;
    private LocalDateTime selectedAt;
}
