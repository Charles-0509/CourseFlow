package com.course.selection.dto;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;

public record GradeRequest(
        @NotNull(message = "成绩不能为空")
        @DecimalMin(value = "0", message = "成绩不能小于 0")
        @DecimalMax(value = "100", message = "成绩不能大于 100")
        BigDecimal score
) {
}
