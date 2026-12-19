package com.example.cms.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.example.cms.dto.EnrollRequest;
import com.example.cms.dto.EnrollmentResponse;
import com.example.cms.entity.Course;
import com.example.cms.entity.Enrollment;
import com.example.cms.exception.DuplicateEnrollmentException;
import com.example.cms.exception.ResourceNotFoundException;
import com.example.cms.repository.EnrollmentRepository;
import java.math.BigDecimal;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.dao.DataIntegrityViolationException;

@ExtendWith(MockitoExtension.class)
class EnrollmentServiceTest {

    @Mock
    private EnrollmentRepository enrollmentRepository;

    @Mock
    private CourseService courseService;

    @InjectMocks
    private EnrollmentService enrollmentService;

    @Test
    void enrollStudent_succeedsWhenNotEnrolled() {
        Course course = new Course("Java 21", "Modern Java", "Jane Doe", 10, new BigDecimal("29.99"));
        when(courseService.findCourseEntityById(1L)).thenReturn(course);
        when(enrollmentRepository.existsByStudentIdAndCourseId(101L, 1L)).thenReturn(false);
        when(enrollmentRepository.saveAndFlush(any(Enrollment.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        EnrollmentResponse response = enrollmentService.enrollStudent(new EnrollRequest(101L, 1L));

        assertEquals(101L, response.studentId());
        assertEquals("Java 21", response.course().title());
    }

    @Test
    void enrollStudent_throwsConflictWhenAlreadyEnrolled() {
        Course course = new Course("Java 21", "Modern Java", "Jane Doe", 10, new BigDecimal("29.99"));
        when(courseService.findCourseEntityById(1L)).thenReturn(course);
        when(enrollmentRepository.existsByStudentIdAndCourseId(101L, 1L)).thenReturn(true);

        assertThrows(
                DuplicateEnrollmentException.class,
                () -> enrollmentService.enrollStudent(new EnrollRequest(101L, 1L))
        );
        verify(enrollmentRepository, never()).saveAndFlush(any(Enrollment.class));
    }

    @Test
    void enrollStudent_throwsNotFoundWhenCourseMissing() {
        when(courseService.findCourseEntityById(99L))
                .thenThrow(new ResourceNotFoundException("Course not found with id: 99"));

        assertThrows(
                ResourceNotFoundException.class,
                () -> enrollmentService.enrollStudent(new EnrollRequest(101L, 99L))
        );
        verify(enrollmentRepository, never()).saveAndFlush(any(Enrollment.class));
    }

    @Test
    void enrollStudent_convertsDataIntegrityViolationToConflict() {
        Course course = new Course("Java 21", "Modern Java", "Jane Doe", 10, new BigDecimal("29.99"));
        when(courseService.findCourseEntityById(1L)).thenReturn(course);
        when(enrollmentRepository.existsByStudentIdAndCourseId(101L, 1L)).thenReturn(false);
        when(enrollmentRepository.saveAndFlush(any(Enrollment.class)))
                .thenThrow(new DataIntegrityViolationException("Duplicate key"));

        assertThrows(
                DuplicateEnrollmentException.class,
                () -> enrollmentService.enrollStudent(new EnrollRequest(101L, 1L))
        );
    }
}
