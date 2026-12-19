package com.example.cms.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;

@Schema(description = "Request body for creating a new course")
public record CreateCourseRequest(

        @Schema(description = "Course title", example = "Spring Boot for Beginners")
        @NotBlank(message = "Course title must not be blank")
        @Size(max = 150, message = "Course title must not exceed 150 characters")
        String title,

        @Schema(description = "Course description", example = "Learn how to build REST APIs with Spring Boot and MySQL.")
        @NotBlank(message = "Course description must not be blank")
        @Size(max = 2000, message = "Course description must not exceed 2000 characters")
        String description,

        @Schema(description = "Instructor name", example = "Jane Doe")
        @NotBlank(message = "Instructor must not be blank")
        @Size(max = 100, message = "Instructor must not exceed 100 characters")
        String instructor,

        @Schema(description = "Total course duration in hours", example = "12")
        @NotNull(message = "Duration in hours is required")
        @Positive(message = "Duration in hours must be greater than 0")
        Integer durationHours,

        @Schema(description = "Course price (0 or greater)", example = "49.99")
        @NotNull(message = "Price is required")
        @DecimalMin(value = "0.0", inclusive = true, message = "Price must not be negative")
        @Digits(integer = 8, fraction = 2, message = "Price must have at most 8 integer digits and 2 decimal places")
        BigDecimal price
) {
}
