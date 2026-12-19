package com.example.cms.controller;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.example.cms.dto.CourseResponse;
import com.example.cms.dto.CreateCourseRequest;
import com.example.cms.dto.PagedCourseResponse;
import com.example.cms.exception.ResourceNotFoundException;
import com.example.cms.service.CourseService;
import java.math.BigDecimal;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

@WebMvcTest(CourseController.class)
class CourseControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private CourseService courseService;

    @Test
    void createCourse_returnsCreated() throws Exception {
        CourseResponse response = new CourseResponse(
                1L,
                "Spring Boot Basics",
                "Learn Spring Boot REST APIs.",
                "Jane Doe",
                12,
                new BigDecimal("49.99")
        );
        when(courseService.createCourse(any(CreateCourseRequest.class))).thenReturn(response);

        String requestBody = """
                {
                  "title": "Spring Boot Basics",
                  "description": "Learn Spring Boot REST APIs.",
                  "instructor": "Jane Doe",
                  "durationHours": 12,
                  "price": 49.99
                }
                """;

        mockMvc.perform(post("/api/courses")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBody))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.title").value("Spring Boot Basics"))
                .andExpect(jsonPath("$.instructor").value("Jane Doe"))
                .andExpect(jsonPath("$.durationHours").value(12))
                .andExpect(jsonPath("$.price").value(49.99));
    }

    @Test
    void createCourse_withBlankTitleAndNegativePrice_returnsBadRequest() throws Exception {
        String requestBody = """
                {
                  "title": "   ",
                  "description": "Learn Spring Boot REST APIs.",
                  "instructor": "Jane Doe",
                  "durationHours": 0,
                  "price": -10.00
                }
                """;

        mockMvc.perform(post("/api/courses")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBody))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.error").value("Bad Request"))
                .andExpect(jsonPath("$.fieldErrors.title").value("Course title must not be blank"))
                .andExpect(jsonPath("$.fieldErrors.durationHours").value("Duration in hours must be greater than 0"))
                .andExpect(jsonPath("$.fieldErrors.price").value("Price must not be negative"));
    }

    @Test
    void listCourses_withSearchAndPagination_returnsOk() throws Exception {
        CourseResponse course = new CourseResponse(
                1L,
                "Spring Boot Basics",
                "Learn Spring Boot REST APIs.",
                "Jane Doe",
                12,
                new BigDecimal("49.99")
        );
        PagedCourseResponse paged = new PagedCourseResponse(List.of(course), 0, 5, 1, 1, true, true);
        when(courseService.listCourses(eq("spring"), eq(0), eq(5))).thenReturn(paged);

        mockMvc.perform(get("/api/courses")
                        .param("title", "spring")
                        .param("page", "0")
                        .param("size", "5"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].id").value(1))
                .andExpect(jsonPath("$.content[0].title").value("Spring Boot Basics"))
                .andExpect(jsonPath("$.page").value(0))
                .andExpect(jsonPath("$.size").value(5))
                .andExpect(jsonPath("$.totalElements").value(1));
    }

    @Test
    void listCourses_withNegativePage_returnsBadRequest() throws Exception {
        mockMvc.perform(get("/api/courses").param("page", "-1"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.fieldErrors.page").value("Page must be 0 or greater"));
    }

    @Test
    void getCourseById_whenFound_returnsOk() throws Exception {
        CourseResponse response = new CourseResponse(
                2L,
                "MySQL Fundamentals",
                "Master relational databases.",
                "John Smith",
                8,
                BigDecimal.ZERO
        );
        when(courseService.getCourseById(2L)).thenReturn(response);

        mockMvc.perform(get("/api/courses/2"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(2))
                .andExpect(jsonPath("$.title").value("MySQL Fundamentals"));
    }

    @Test
    void getCourseById_whenMissing_returnsNotFound() throws Exception {
        when(courseService.getCourseById(99L))
                .thenThrow(new ResourceNotFoundException("Course not found with id: 99"));

        mockMvc.perform(get("/api/courses/99"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.error").value("Not Found"))
                .andExpect(jsonPath("$.message").value("Course not found with id: 99"));
    }

    @Test
    void getCourseById_whenInvalidType_returnsBadRequest() throws Exception {
        mockMvc.perform(get("/api/courses/abc"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400));
    }
}
