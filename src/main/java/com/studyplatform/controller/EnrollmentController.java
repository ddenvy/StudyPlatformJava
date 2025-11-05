package com.studyplatform.controller;

import com.studyplatform.dto.EnrollmentDTO;
import com.studyplatform.service.EnrollmentService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class EnrollmentController {

    private final EnrollmentService enrollmentService;

    @PostMapping("/courses/{courseId}/enroll")
    public ResponseEntity<EnrollmentDTO> enrollStudent(
            @PathVariable Long courseId,
            @RequestParam Long userId) {
        var enrollment = enrollmentService.enrollStudent(courseId, userId);
        return ResponseEntity.status(HttpStatus.CREATED).body(mapToDTO(enrollment));
    }

    @DeleteMapping("/courses/{courseId}/enroll/{userId}")
    public ResponseEntity<Void> unenrollStudent(
            @PathVariable Long courseId,
            @PathVariable Long userId) {
        enrollmentService.unenrollStudent(courseId, userId);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/users/{userId}/courses")
    public ResponseEntity<List<EnrollmentDTO>> getCoursesByStudent(@PathVariable Long userId) {
        List<EnrollmentDTO> enrollments = enrollmentService.getEnrollmentsByStudent(userId).stream()
            .map(this::mapToDTO)
            .collect(Collectors.toList());
        return ResponseEntity.ok(enrollments);
    }

    @GetMapping("/courses/{courseId}/students")
    public ResponseEntity<List<EnrollmentDTO>> getStudentsByCourse(@PathVariable Long courseId) {
        List<EnrollmentDTO> enrollments = enrollmentService.getEnrollmentsByCourse(courseId).stream()
            .map(this::mapToDTO)
            .collect(Collectors.toList());
        return ResponseEntity.ok(enrollments);
    }

    private EnrollmentDTO mapToDTO(com.studyplatform.entity.Enrollment enrollment) {
        return EnrollmentDTO.builder()
            .id(enrollment.getId())
            .userId(enrollment.getStudent() != null ? enrollment.getStudent().getId() : null)
            .userName(enrollment.getStudent() != null ? enrollment.getStudent().getName() : null)
            .courseId(enrollment.getCourse() != null ? enrollment.getCourse().getId() : null)
            .courseTitle(enrollment.getCourse() != null ? enrollment.getCourse().getTitle() : null)
            .enrollDate(enrollment.getEnrollDate())
            .status(enrollment.getStatus().name())
            .build();
    }
}

