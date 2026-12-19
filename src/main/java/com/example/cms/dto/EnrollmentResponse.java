package com.example.cms.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import java.time.Instant;

@Schema(description = "Enrollment details including the enrolled course")
public record EnrollmentResponse(

        @Schema(description = "Unique enrollment ID", example = "1")
        Long enrollmentId,

        @Schema(description = "ID of the enrolled student", example = "101")
        Long studentId,

        @Schema(description = "Timestamp when the student enrolled")
        Instant enrolledAt,

        @Schema(description = "Details of the enrolled course")
        CourseResponse course
) {
}
