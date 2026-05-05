package com.course.selection.dto;

import lombok.Data;

import java.math.BigDecimal;

@Data
public class CourseOfferingView {
    private Long offeringId;
    private Long courseId;
    private String courseCode;
    private String courseName;
    private BigDecimal credit;
    private String courseType;
    private Long teacherId;
    private String teacherName;
    private String semester;
    private Integer capacity;
    private Integer selectedCount;
    private Integer remaining;
    private String classTime;
    private String location;
    private String status;
}
