package com.studyplatform.controller;

import com.studyplatform.dto.CourseReviewDTO;
import com.studyplatform.entity.CourseReview;
import com.studyplatform.service.CourseReviewService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class CourseReviewController {

    private final CourseReviewService courseReviewService;

    @PostMapping("/courses/{courseId}/reviews")
    public ResponseEntity<CourseReviewDTO> createReview(
            @PathVariable Long courseId,
            @RequestParam Long studentId,
            @RequestBody CourseReview review) {
        CourseReview created = courseReviewService.createReview(courseId, studentId, review);
        return ResponseEntity.status(HttpStatus.CREATED).body(mapToDTO(created));
    }

    @GetMapping("/courses/{courseId}/reviews")
    public ResponseEntity<List<CourseReviewDTO>> getReviewsByCourse(@PathVariable Long courseId) {
        List<CourseReviewDTO> reviews = courseReviewService.getReviewsByCourse(courseId).stream()
            .map(this::mapToDTO)
            .collect(Collectors.toList());
        return ResponseEntity.ok(reviews);
    }

    @PutMapping("/reviews/{id}")
    public ResponseEntity<CourseReviewDTO> updateReview(@PathVariable Long id, @RequestBody CourseReview review) {
        CourseReview updated = courseReviewService.updateReview(id, review);
        return ResponseEntity.ok(mapToDTO(updated));
    }

    private CourseReviewDTO mapToDTO(CourseReview review) {
        return CourseReviewDTO.builder()
            .id(review.getId())
            .courseId(review.getCourse() != null ? review.getCourse().getId() : null)
            .courseTitle(review.getCourse() != null ? review.getCourse().getTitle() : null)
            .studentId(review.getStudent() != null ? review.getStudent().getId() : null)
            .studentName(review.getStudent() != null ? review.getStudent().getName() : null)
            .rating(review.getRating())
            .comment(review.getComment())
            .createdAt(review.getCreatedAt())
            .build();
    }
}

