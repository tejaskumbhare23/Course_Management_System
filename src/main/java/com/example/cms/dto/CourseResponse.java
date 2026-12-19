package com.example.cms.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import java.math.BigDecimal;

@Schema(description = "Course details returned by the API")
public record CourseResponse(

        @Schema(description = "Unique course ID", example = "1")
        Long id,

        @Schema(description = "Course title", example = "Spring Boot for Beginners")
        String title,

        @Schema(description = "Course description", example = "Learn how to build REST APIs with Spring Boot and MySQL.")
        String description,

        @Schema(description = "Instructor name", example = "Jane Doe")
        String instructor,

        @Schema(description = "Total course duration in hours", example = "12")
        Integer durationHours,

        @Schema(description = "Course price", example = "49.99")
        BigDecimal price
) {
}
