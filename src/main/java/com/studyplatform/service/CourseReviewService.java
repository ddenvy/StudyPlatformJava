package com.studyplatform.service;

import com.studyplatform.entity.CourseReview;
import com.studyplatform.entity.User;
import com.studyplatform.exception.EntityNotFoundException;
import com.studyplatform.repository.CourseReviewRepository;
import com.studyplatform.repository.CourseRepository;
import com.studyplatform.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class CourseReviewService {

    private final CourseReviewRepository courseReviewRepository;
    private final CourseRepository courseRepository;
    private final UserRepository userRepository;

    @Transactional
    public CourseReview createReview(Long courseId, Long studentId, CourseReview review) {
        if (courseReviewRepository.existsByCourseIdAndStudentId(courseId, studentId)) {
            throw new IllegalArgumentException("Student has already reviewed this course");
        }

        User student = userRepository.findById(studentId)
            .orElseThrow(() -> new EntityNotFoundException("Student with id " + studentId + " not found"));
        
        if (student.getRole() != User.UserRole.STUDENT) {
            throw new IllegalArgumentException("User must be a student");
        }

        if (!courseRepository.existsById(courseId)) {
            throw new EntityNotFoundException("Course with id " + courseId + " not found");
        }

        review.setCourse(courseRepository.getReferenceById(courseId));
        review.setStudent(student);

        return courseReviewRepository.save(review);
    }

    @Transactional
    public CourseReview updateReview(Long id, CourseReview updatedReview) {
        CourseReview review = getReviewById(id);
        if (updatedReview.getRating() != null) {
            review.setRating(updatedReview.getRating());
        }
        if (updatedReview.getComment() != null) {
            review.setComment(updatedReview.getComment());
        }
        return courseReviewRepository.save(review);
    }

    public CourseReview getReviewById(Long id) {
        return courseReviewRepository.findById(id)
            .orElseThrow(() -> new EntityNotFoundException("Review with id " + id + " not found"));
    }

    public List<CourseReview> getReviewsByCourse(Long courseId) {
        return courseReviewRepository.findByCourseId(courseId);
    }

    public List<CourseReview> getReviewsByStudent(Long studentId) {
        return courseReviewRepository.findByStudentId(studentId);
    }
}

