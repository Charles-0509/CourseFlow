package com.course.selection.dto;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
public class SelectionView {
    private Long selectionId;
    private Long offeringId;
    private Long studentId;
    private String studentNo;
    private String studentName;
    private String courseCode;
    private String courseName;
    private BigDecimal credit;
    private String teacherName;
    private String semester;
    private String classTime;
    private String location;
    private String status;
    private BigDecimal score;
    private LocalDateTime selectedAt;
}
