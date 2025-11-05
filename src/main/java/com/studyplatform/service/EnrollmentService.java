package com.studyplatform.service;

import com.studyplatform.entity.Enrollment;
import com.studyplatform.entity.User;
import com.studyplatform.exception.DuplicateEnrollmentException;
import com.studyplatform.exception.EntityNotFoundException;
import com.studyplatform.repository.EnrollmentRepository;
import com.studyplatform.repository.CourseRepository;
import com.studyplatform.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class EnrollmentService {

    private final EnrollmentRepository enrollmentRepository;
    private final UserRepository userRepository;
    private final CourseRepository courseRepository;

    @Transactional
    public Enrollment enrollStudent(Long courseId, Long studentId) {
        if (enrollmentRepository.existsByUserIdAndCourseId(studentId, courseId)) {
            throw new DuplicateEnrollmentException("Student is already enrolled in this course");
        }

        User student = userRepository.findById(studentId)
            .orElseThrow(() -> new EntityNotFoundException("Student with id " + studentId + " not found"));
        
        if (student.getRole() != User.UserRole.STUDENT) {
            throw new IllegalArgumentException("User must be a student");
        }

        if (!courseRepository.existsById(courseId)) {
            throw new EntityNotFoundException("Course with id " + courseId + " not found");
        }

        Enrollment enrollment = Enrollment.builder()
            .student(student)
            .course(courseRepository.getReferenceById(courseId))
            .status(Enrollment.EnrollmentStatus.ACTIVE)
            .build();

        return enrollmentRepository.save(enrollment);
    }

    @Transactional
    public void unenrollStudent(Long courseId, Long studentId) {
        Enrollment enrollment = enrollmentRepository.findByUserIdAndCourseId(studentId, courseId)
            .orElseThrow(() -> new EntityNotFoundException("Enrollment not found"));
        enrollmentRepository.delete(enrollment);
    }

    public List<Enrollment> getEnrollmentsByStudent(Long studentId) {
        return enrollmentRepository.findByUserIdWithDetails(studentId);
    }

    public List<Enrollment> getEnrollmentsByCourse(Long courseId) {
        return enrollmentRepository.findByCourseIdWithStudents(courseId);
    }

    public boolean checkEnrollmentExists(Long studentId, Long courseId) {
        return enrollmentRepository.existsByUserIdAndCourseId(studentId, courseId);
    }
}

