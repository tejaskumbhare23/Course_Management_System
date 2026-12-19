package com.example.cms.service;

import com.example.cms.dto.CourseResponse;
import com.example.cms.dto.CreateCourseRequest;
import com.example.cms.dto.PagedCourseResponse;
import com.example.cms.entity.Course;
import com.example.cms.exception.ResourceNotFoundException;
import com.example.cms.repository.CourseRepository;
import java.util.List;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class CourseService {

    private final CourseRepository courseRepository;

    public CourseService(CourseRepository courseRepository) {
        this.courseRepository = courseRepository;
    }

    @Transactional
    public CourseResponse createCourse(CreateCourseRequest request) {
        Course course = new Course(
                request.title().trim(),
                request.description().trim(),
                request.instructor().trim(),
                request.durationHours(),
                request.price()
        );
        Course saved = courseRepository.save(course);
        return toResponse(saved);
    }

    @Transactional(readOnly = true)
    public PagedCourseResponse listCourses(String title, int page, int size) {
        Pageable pageable = PageRequest.of(page, size, Sort.by("id").ascending());
        Page<Course> coursePage;

        if (title != null && !title.isBlank()) {
            coursePage = courseRepository.findByTitleContainingIgnoreCase(title.trim(), pageable);
        } else {
            coursePage = courseRepository.findAll(pageable);
        }

        List<CourseResponse> content = coursePage.getContent()
                .stream()
                .map(CourseService::toResponse)
                .toList();

        return new PagedCourseResponse(
                content,
                coursePage.getNumber(),
                coursePage.getSize(),
                coursePage.getTotalElements(),
                coursePage.getTotalPages(),
                coursePage.isFirst(),
                coursePage.isLast()
        );
    }

    @Transactional(readOnly = true)
    public CourseResponse getCourseById(Long id) {
        Course course = findCourseEntityById(id);
        return toResponse(course);
    }

    @Transactional(readOnly = true)
    public Course findCourseEntityById(Long id) {
        return courseRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Course not found with id: " + id));
    }

    public static CourseResponse toResponse(Course course) {
        return new CourseResponse(
                course.getId(),
                course.getTitle(),
                course.getDescription(),
                course.getInstructor(),
                course.getDurationHours(),
                course.getPrice()
        );
    }
}
