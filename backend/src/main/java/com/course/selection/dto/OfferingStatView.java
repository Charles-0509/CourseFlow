package com.course.selection.dto;

import lombok.Data;

import java.math.BigDecimal;

@Data
public class OfferingStatView {
    private Long offeringId;
    private String courseName;
    private String teacherName;
    private String semester;
    private Integer capacity;
    private Integer selectedCount;
    private BigDecimal averageScore;
}
