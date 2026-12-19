package com.example.cms.controller;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.example.cms.dto.CourseResponse;
import com.example.cms.dto.EnrollRequest;
import com.example.cms.dto.EnrollmentResponse;
import com.example.cms.exception.DuplicateEnrollmentException;
import com.example.cms.exception.ResourceNotFoundException;
import com.example.cms.service.EnrollmentService;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

@WebMvcTest(EnrollmentController.class)
class EnrollmentControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private EnrollmentService enrollmentService;

    @Test
    void enrollStudent_returnsCreated() throws Exception {
        CourseResponse course = new CourseResponse(
                1L,
                "Spring Boot Basics",
                "Learn Spring Boot REST APIs.",
                "Jane Doe",
                12,
                new BigDecimal("49.99")
        );
        EnrollmentResponse response = new EnrollmentResponse(
                10L,
                101L,
                Instant.parse("2026-12-19T12:00:00Z"),
                course
        );
        when(enrollmentService.enrollStudent(any(EnrollRequest.class))).thenReturn(response);

        String requestBody = """
                {
                  "studentId": 101,
                  "courseId": 1
                }
                """;

        mockMvc.perform(post("/api/enrollments")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBody))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.enrollmentId").value(10))
                .andExpect(jsonPath("$.studentId").value(101))
                .andExpect(jsonPath("$.course.id").value(1));
    }

    @Test
    void enrollStudent_whenDuplicate_returnsConflict() throws Exception {
        when(enrollmentService.enrollStudent(any(EnrollRequest.class)))
                .thenThrow(new DuplicateEnrollmentException("Student 101 is already enrolled in course 1."));

        String requestBody = """
                {
                  "studentId": 101,
                  "courseId": 1
                }
                """;

        mockMvc.perform(post("/api/enrollments")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBody))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.status").value(409))
                .andExpect(jsonPath("$.error").value("Conflict"))
                .andExpect(jsonPath("$.message").value("Student 101 is already enrolled in course 1."));
    }

    @Test
    void enrollStudent_whenCourseNotFound_returnsNotFound() throws Exception {
        when(enrollmentService.enrollStudent(any(EnrollRequest.class)))
                .thenThrow(new ResourceNotFoundException("Course not found with id: 99"));

        String requestBody = """
                {
                  "studentId": 101,
                  "courseId": 99
                }
                """;

        mockMvc.perform(post("/api/enrollments")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBody))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.message").value("Course not found with id: 99"));
    }

    @Test
    void enrollStudent_withInvalidInput_returnsBadRequest() throws Exception {
        String requestBody = """
                {
                  "studentId": 0,
                  "courseId": null
                }
                """;

        mockMvc.perform(post("/api/enrollments")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBody))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.fieldErrors.studentId").value("Student ID must be a positive number"))
                .andExpect(jsonPath("$.fieldErrors.courseId").value("Course ID is required"));
    }

    @Test
    void getStudentEnrollments_returnsOk() throws Exception {
        CourseResponse course = new CourseResponse(
                1L,
                "Spring Boot Basics",
                "Learn Spring Boot REST APIs.",
                "Jane Doe",
                12,
                new BigDecimal("49.99")
        );
        EnrollmentResponse enrollment = new EnrollmentResponse(
                10L,
                101L,
                Instant.parse("2026-12-19T12:00:00Z"),
                course
        );
        when(enrollmentService.getStudentEnrollments(101L)).thenReturn(List.of(enrollment));

        mockMvc.perform(get("/api/students/101/enrollments"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].enrollmentId").value(10))
                .andExpect(jsonPath("$[0].studentId").value(101))
                .andExpect(jsonPath("$[0].course.title").value("Spring Boot Basics"));
    }
}
