package com.example.cms.repository;

import com.example.cms.entity.Enrollment;
import java.util.List;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

public interface EnrollmentRepository extends JpaRepository<Enrollment, Long> {

    boolean existsByStudentIdAndCourseId(Long studentId, Long courseId);

    @EntityGraph(attributePaths = "course")
    List<Enrollment> findByStudentIdOrderByEnrolledAtDesc(Long studentId);
}
