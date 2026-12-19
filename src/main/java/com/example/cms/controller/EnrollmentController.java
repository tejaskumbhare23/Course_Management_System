package com.example.cms.controller;

import com.example.cms.dto.EnrollRequest;
import com.example.cms.dto.EnrollmentResponse;
import com.example.cms.dto.ErrorResponse;
import com.example.cms.service.EnrollmentService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Positive;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api")
@Tag(name = "Enrollments", description = "APIs for enrolling students in courses and viewing enrollments")
public class EnrollmentController {

    private final EnrollmentService enrollmentService;

    public EnrollmentController(EnrollmentService enrollmentService) {
        this.enrollmentService = enrollmentService;
    }

    @PostMapping("/enrollments")
    @Operation(
            summary = "Enroll a student in a course",
            description = "Creates an enrollment for a student and course. Duplicate enrollments are rejected with 409 Conflict."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Student enrolled successfully"),
            @ApiResponse(
                    responseCode = "400",
                    description = "Invalid enrollment input",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))
            ),
            @ApiResponse(
                    responseCode = "404",
                    description = "Course not found",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))
            ),
            @ApiResponse(
                    responseCode = "409",
                    description = "Student is already enrolled in this course",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))
            )
    })
    public ResponseEntity<EnrollmentResponse> enrollStudent(@Valid @RequestBody EnrollRequest request) {
        EnrollmentResponse enrollment = enrollmentService.enrollStudent(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(enrollment);
    }

    @GetMapping("/students/{studentId}/enrollments")
    @Operation(
            summary = "List a student's enrollments",
            description = "Returns all courses that the given student is currently enrolled in."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Enrollments retrieved successfully"),
            @ApiResponse(
                    responseCode = "400",
                    description = "Invalid student ID",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))
            )
    })
    public ResponseEntity<List<EnrollmentResponse>> getStudentEnrollments(
            @Parameter(description = "Student ID", example = "101")
            @PathVariable @Positive(message = "Student ID must be a positive number") Long studentId
    ) {
        return ResponseEntity.ok(enrollmentService.getStudentEnrollments(studentId));
    }
}
