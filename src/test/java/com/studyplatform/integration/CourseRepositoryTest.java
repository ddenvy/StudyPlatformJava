package com.studyplatform.integration;

import com.studyplatform.entity.Category;
import com.studyplatform.entity.Course;
import com.studyplatform.entity.Module;
import com.studyplatform.entity.User;
import com.studyplatform.repository.CategoryRepository;
import com.studyplatform.repository.CourseRepository;
import com.studyplatform.repository.ModuleRepository;
import com.studyplatform.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
@ActiveProfiles("test")
@Transactional
class CourseRepositoryTest {

    @Autowired
    private CourseRepository courseRepository;

    @Autowired
    private CategoryRepository categoryRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private ModuleRepository moduleRepository;

    private Category category;
    private User teacher;

    @BeforeEach
    void setUp() {
        category = Category.builder()
            .name("Programming")
            .build();
        category = categoryRepository.save(category);

        teacher = User.builder()
            .name("John Teacher")
            .email("teacher@example.com")
            .role(User.UserRole.TEACHER)
            .build();
        teacher = userRepository.save(teacher);
    }

    @Test
    void testCreateCourse() {
        Course course = Course.builder()
            .title("Java Basics")
            .description("Introduction to Java")
            .category(category)
            .teacher(teacher)
            .duration(40)
            .startDate(LocalDate.now())
            .build();

        Course saved = courseRepository.save(course);

        assertThat(saved.getId()).isNotNull();
        assertThat(saved.getTitle()).isEqualTo("Java Basics");
        assertThat(saved.getCategory().getName()).isEqualTo("Programming");
        assertThat(saved.getTeacher().getName()).isEqualTo("John Teacher");
    }

    @Test
    void testCreateCourseWithModules() {
        Course course = Course.builder()
            .title("Hibernate Course")
            .description("Learn Hibernate")
            .category(category)
            .teacher(teacher)
            .build();

        Course savedCourse = courseRepository.save(course);

        Module module1 = Module.builder()
            .course(savedCourse)
            .title("Module 1")
            .orderIndex(1)
            .build();

        Module module2 = Module.builder()
            .course(savedCourse)
            .title("Module 2")
            .orderIndex(2)
            .build();

        moduleRepository.save(module1);
        moduleRepository.save(module2);

        Course found = courseRepository.findById(savedCourse.getId()).orElseThrow();
        assertThat(found.getModules()).hasSize(2);
    }

    @Test
    void testFindByCategoryId() {
        Course course1 = Course.builder()
            .title("Course 1")
            .category(category)
            .teacher(teacher)
            .build();
        courseRepository.save(course1);

        Course course2 = Course.builder()
            .title("Course 2")
            .category(category)
            .teacher(teacher)
            .build();
        courseRepository.save(course2);

        List<Course> courses = courseRepository.findByCategoryId(category.getId());
        assertThat(courses).hasSize(2);
    }

    @Test
    void testFindByTeacherId() {
        Course course1 = Course.builder()
            .title("Course 1")
            .category(category)
            .teacher(teacher)
            .build();
        courseRepository.save(course1);

        List<Course> courses = courseRepository.findByTeacherId(teacher.getId());
        assertThat(courses).hasSize(1);
        assertThat(courses.get(0).getTitle()).isEqualTo("Course 1");
    }
}

