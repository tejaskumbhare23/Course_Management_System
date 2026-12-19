package com.example.cms.service;

import com.example.cms.dto.EnrollRequest;
import com.example.cms.dto.EnrollmentResponse;
import com.example.cms.entity.Course;
import com.example.cms.entity.Enrollment;
import com.example.cms.exception.DuplicateEnrollmentException;
import com.example.cms.repository.EnrollmentRepository;
import java.util.List;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class EnrollmentService {

    private final EnrollmentRepository enrollmentRepository;
    private final CourseService courseService;

    public EnrollmentService(EnrollmentRepository enrollmentRepository, CourseService courseService) {
        this.enrollmentRepository = enrollmentRepository;
        this.courseService = courseService;
    }

    @Transactional
    public EnrollmentResponse enrollStudent(EnrollRequest request) {
        Long studentId = request.studentId();
        Long courseId = request.courseId();

        Course course = courseService.findCourseEntityById(courseId);

        if (enrollmentRepository.existsByStudentIdAndCourseId(studentId, courseId)) {
            throw new DuplicateEnrollmentException(
                    "Student " + studentId + " is already enrolled in course " + courseId + "."
            );
        }

        try {
            Enrollment enrollment = new Enrollment(studentId, course);
            Enrollment saved = enrollmentRepository.saveAndFlush(enrollment);
            return toResponse(saved);
        } catch (DataIntegrityViolationException ex) {
            // Handles rare concurrent duplicate enrollment attempts
            throw new DuplicateEnrollmentException(
                    "Student " + studentId + " is already enrolled in course " + courseId + "."
            );
        }
    }

    @Transactional(readOnly = true)
    public List<EnrollmentResponse> getStudentEnrollments(Long studentId) {
        return enrollmentRepository.findByStudentIdOrderByEnrolledAtDesc(studentId)
                .stream()
                .map(this::toResponse)
                .toList();
    }

    private EnrollmentResponse toResponse(Enrollment enrollment) {
        return new EnrollmentResponse(
                enrollment.getId(),
                enrollment.getStudentId(),
                enrollment.getEnrolledAt(),
                CourseService.toResponse(enrollment.getCourse())
        );
    }
}
