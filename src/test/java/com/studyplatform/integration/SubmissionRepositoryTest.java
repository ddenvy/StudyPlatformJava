package com.studyplatform.integration;

import com.studyplatform.entity.Assignment;
import com.studyplatform.entity.Category;
import com.studyplatform.entity.Course;
import com.studyplatform.entity.Lesson;
import com.studyplatform.entity.Module;
import com.studyplatform.entity.Submission;
import com.studyplatform.entity.User;
import com.studyplatform.repository.AssignmentRepository;
import com.studyplatform.repository.CategoryRepository;
import com.studyplatform.repository.CourseRepository;
import com.studyplatform.repository.LessonRepository;
import com.studyplatform.repository.ModuleRepository;
import com.studyplatform.repository.SubmissionRepository;
import com.studyplatform.repository.UserRepository;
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
class SubmissionRepositoryTest {

    @Autowired
    private SubmissionRepository submissionRepository;

    @Autowired
    private AssignmentRepository assignmentRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private LessonRepository lessonRepository;

    @Autowired
    private ModuleRepository moduleRepository;

    @Autowired
    private CourseRepository courseRepository;

    @Autowired
    private CategoryRepository categoryRepository;

    private User student;
    private Assignment assignment;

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

        Course course = Course.builder()
            .title("Java Course")
            .category(category)
            .teacher(teacher)
            .build();
        course = courseRepository.save(course);

        Module module = Module.builder()
            .course(course)
            .title("Module 1")
            .orderIndex(1)
            .build();
        module = moduleRepository.save(module);

        Lesson lesson = Lesson.builder()
            .module(module)
            .title("Lesson 1")
            .orderIndex(1)
            .build();
        lesson = lessonRepository.save(lesson);

        assignment = Assignment.builder()
            .lesson(lesson)
            .title("Assignment 1")
            .description("Complete this assignment")
            .maxScore(100)
            .build();
        assignment = assignmentRepository.save(assignment);

        student = User.builder()
            .name("Student")
            .email("student@example.com")
            .role(User.UserRole.STUDENT)
            .build();
        student = userRepository.save(student);
    }

    @Test
    void testCreateSubmission() {
        Submission submission = Submission.builder()
            .assignment(assignment)
            .student(student)
            .content("My solution")
            .status(Submission.SubmissionStatus.SUBMITTED)
            .build();

        Submission saved = submissionRepository.save(submission);

        assertThat(saved.getId()).isNotNull();
        assertThat(saved.getContent()).isEqualTo("My solution");
        assertThat(saved.getStudent().getName()).isEqualTo("Student");
        assertThat(saved.getAssignment().getTitle()).isEqualTo("Assignment 1");
    }

    @Test
    void testFindByAssignmentId() {
        Submission submission = Submission.builder()
            .assignment(assignment)
            .student(student)
            .content("Solution")
            .build();
        submissionRepository.save(submission);

        var submissions = submissionRepository.findByAssignmentId(assignment.getId());
        assertThat(submissions).hasSize(1);
    }

    @Test
    void testExistsByStudentIdAndAssignmentId() {
        Submission submission = Submission.builder()
            .assignment(assignment)
            .student(student)
            .content("Solution")
            .build();
        submissionRepository.save(submission);

        boolean exists = submissionRepository.existsByStudentIdAndAssignmentId(
            student.getId(), assignment.getId());
        assertThat(exists).isTrue();
    }
}

