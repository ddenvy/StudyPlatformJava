package com.studyplatform.integration;

import com.studyplatform.entity.*;
import com.studyplatform.exception.DuplicateEnrollmentException;
import com.studyplatform.repository.*;
import com.studyplatform.service.EnrollmentService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@SpringBootTest
@ActiveProfiles("test")
@Transactional
class EnrollmentServiceTest {

    @Autowired
    private EnrollmentService enrollmentService;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private CourseRepository courseRepository;

    @Autowired
    private CategoryRepository categoryRepository;

    private User student;
    private Course course;

    @BeforeEach
    void setUp() {
        Category category = Category.builder().name("Programming").build();
        category = categoryRepository.save(category);

        User teacher = User.builder()
            .name("Teacher")
            .email("teacher@example.com")
            .role(User.UserRole.TEACHER)
            .build();
        teacher = userRepository.save(teacher);

        course = Course.builder()
            .title("Java Course")
            .category(category)
            .teacher(teacher)
            .build();
        course = courseRepository.save(course);

        student = User.builder()
            .name("Student")
            .email("student@example.com")
            .role(User.UserRole.STUDENT)
            .build();
        student = userRepository.save(student);
    }

    @Test
    void testEnrollStudent() {
        var enrollment = enrollmentService.enrollStudent(course.getId(), student.getId());

        assertThat(enrollment.getId()).isNotNull();
        assertThat(enrollment.getStudent().getId()).isEqualTo(student.getId());
        assertThat(enrollment.getCourse().getId()).isEqualTo(course.getId());
        assertThat(enrollment.getStatus()).isEqualTo(Enrollment.EnrollmentStatus.ACTIVE);
    }

    @Test
    void testDuplicateEnrollment() {
        enrollmentService.enrollStudent(course.getId(), student.getId());

        assertThatThrownBy(() -> {
            enrollmentService.enrollStudent(course.getId(), student.getId());
        }).isInstanceOf(DuplicateEnrollmentException.class);
    }

    @Test
    void testUnenrollStudent() {
        enrollmentService.enrollStudent(course.getId(), student.getId());

        enrollmentService.unenrollStudent(course.getId(), student.getId());

        boolean exists = enrollmentService.checkEnrollmentExists(student.getId(), course.getId());
        assertThat(exists).isFalse();
    }

    @Test
    void testGetEnrollmentsByStudent() {
        enrollmentService.enrollStudent(course.getId(), student.getId());

        var enrollments = enrollmentService.getEnrollmentsByStudent(student.getId());
        assertThat(enrollments).hasSize(1);
    }
}

