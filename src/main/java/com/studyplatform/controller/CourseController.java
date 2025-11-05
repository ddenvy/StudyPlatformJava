package com.studyplatform.controller;

import com.studyplatform.dto.CourseDTO;
import com.studyplatform.dto.CourseDetailDTO;
import com.studyplatform.entity.Course;
import com.studyplatform.service.CourseService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/courses")
@RequiredArgsConstructor
public class CourseController {

    private final CourseService courseService;

    @PostMapping
    public ResponseEntity<CourseDTO> createCourse(@RequestBody Course course) {
        Course created = courseService.createCourse(course);
        return ResponseEntity.status(HttpStatus.CREATED).body(mapToDTO(created));
    }

    @GetMapping
    public ResponseEntity<List<CourseDTO>> getAllCourses() {
        List<CourseDTO> courses = courseService.getAllCourses().stream()
            .map(this::mapToDTO)
            .collect(Collectors.toList());
        return ResponseEntity.ok(courses);
    }

    @GetMapping("/{id}")
    public ResponseEntity<CourseDTO> getCourseById(@PathVariable Long id) {
        Course course = courseService.getCourseById(id);
        return ResponseEntity.ok(mapToDTO(course));
    }

    @GetMapping("/{id}/details")
    public ResponseEntity<CourseDetailDTO> getCourseDetails(@PathVariable Long id) {
        Course course = courseService.getCourseByIdWithModules(id);
        return ResponseEntity.ok(mapToDetailDTO(course));
    }

    @PutMapping("/{id}")
    public ResponseEntity<CourseDTO> updateCourse(@PathVariable Long id, @RequestBody Course course) {
        Course updated = courseService.updateCourse(id, course);
        return ResponseEntity.ok(mapToDTO(updated));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteCourse(@PathVariable Long id) {
        courseService.deleteCourse(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/category/{categoryId}")
    public ResponseEntity<List<CourseDTO>> getCoursesByCategory(@PathVariable Long categoryId) {
        List<CourseDTO> courses = courseService.getCoursesByCategory(categoryId).stream()
            .map(this::mapToDTO)
            .collect(Collectors.toList());
        return ResponseEntity.ok(courses);
    }

    @GetMapping("/teacher/{teacherId}")
    public ResponseEntity<List<CourseDTO>> getCoursesByTeacher(@PathVariable Long teacherId) {
        List<CourseDTO> courses = courseService.getCoursesByTeacher(teacherId).stream()
            .map(this::mapToDTO)
            .collect(Collectors.toList());
        return ResponseEntity.ok(courses);
    }

    private CourseDTO mapToDTO(Course course) {
        return CourseDTO.builder()
            .id(course.getId())
            .title(course.getTitle())
            .description(course.getDescription())
            .categoryId(course.getCategory() != null ? course.getCategory().getId() : null)
            .categoryName(course.getCategory() != null ? course.getCategory().getName() : null)
            .teacherId(course.getTeacher() != null ? course.getTeacher().getId() : null)
            .teacherName(course.getTeacher() != null ? course.getTeacher().getName() : null)
            .duration(course.getDuration())
            .startDate(course.getStartDate())
            .createdAt(course.getCreatedAt())
            .build();
    }

    private CourseDetailDTO mapToDetailDTO(Course course) {
        return CourseDetailDTO.builder()
            .id(course.getId())
            .title(course.getTitle())
            .description(course.getDescription())
            .categoryId(course.getCategory() != null ? course.getCategory().getId() : null)
            .categoryName(course.getCategory() != null ? course.getCategory().getName() : null)
            .teacherId(course.getTeacher() != null ? course.getTeacher().getId() : null)
            .teacherName(course.getTeacher() != null ? course.getTeacher().getName() : null)
            .duration(course.getDuration())
            .build();
    }
}

