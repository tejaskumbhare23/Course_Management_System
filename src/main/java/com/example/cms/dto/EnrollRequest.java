package com.example.cms.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

@Schema(description = "Request body for enrolling a student in a course")
public record EnrollRequest(

        @Schema(description = "ID of the student", example = "101")
        @NotNull(message = "Student ID is required")
        @Positive(message = "Student ID must be a positive number")
        Long studentId,

        @Schema(description = "ID of the course", example = "1")
        @NotNull(message = "Course ID is required")
        @Positive(message = "Course ID must be a positive number")
        Long courseId
) {
}
