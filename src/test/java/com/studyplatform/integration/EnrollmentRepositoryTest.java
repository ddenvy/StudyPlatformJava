package com.studyplatform.integration;

import com.studyplatform.entity.*;
import com.studyplatform.repository.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
@ActiveProfiles("test")
@Transactional
class EnrollmentRepositoryTest {

    @Autowired
    private EnrollmentRepository enrollmentRepository;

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
        Category category = Category.builder()
            .name("Programming")
            .build();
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
    void testCreateEnrollment() {
        Enrollment enrollment = Enrollment.builder()
            .student(student)
            .course(course)
            .status(Enrollment.EnrollmentStatus.ACTIVE)
            .build();

        Enrollment saved = enrollmentRepository.save(enrollment);

        assertThat(saved.getId()).isNotNull();
        assertThat(saved.getStudent().getName()).isEqualTo("Student");
        assertThat(saved.getCourse().getTitle()).isEqualTo("Java Course");
        assertThat(saved.getStatus()).isEqualTo(Enrollment.EnrollmentStatus.ACTIVE);
    }

    @Test
    void testFindByUserId() {
        Enrollment enrollment = Enrollment.builder()
            .student(student)
            .course(course)
            .build();
        enrollmentRepository.save(enrollment);

        var enrollments = enrollmentRepository.findByUserId(student.getId());
        assertThat(enrollments).hasSize(1);
    }

    @Test
    void testFindByCourseId() {
        Enrollment enrollment = Enrollment.builder()
            .student(student)
            .course(course)
            .build();
        enrollmentRepository.save(enrollment);

        var enrollments = enrollmentRepository.findByCourseId(course.getId());
        assertThat(enrollments).hasSize(1);
    }

    @Test
    void testExistsByUserIdAndCourseId() {
        Enrollment enrollment = Enrollment.builder()
            .student(student)
            .course(course)
            .build();
        enrollmentRepository.save(enrollment);

        boolean exists = enrollmentRepository.existsByUserIdAndCourseId(student.getId(), course.getId());
        assertThat(exists).isTrue();
    }
}

