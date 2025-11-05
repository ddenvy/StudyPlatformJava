package com.studyplatform.integration;

import com.studyplatform.entity.Category;
import com.studyplatform.entity.Course;
import com.studyplatform.entity.Module;
import com.studyplatform.entity.User;
import com.studyplatform.repository.CategoryRepository;
import com.studyplatform.repository.CourseRepository;
import com.studyplatform.repository.ModuleRepository;
import com.studyplatform.repository.UserRepository;
import com.studyplatform.service.CourseService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
@ActiveProfiles("test")
@Transactional
class CourseServiceTest {

    @Autowired
    private CourseService courseService;

    @Autowired
    private CategoryRepository categoryRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private CourseRepository courseRepository;

    @Autowired
    private ModuleRepository moduleRepository;

    private Category category;
    private User teacher;

    @BeforeEach
    void setUp() {
        category = Category.builder().name("Programming").build();
        category = categoryRepository.save(category);

        teacher = User.builder()
            .name("Teacher")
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
            .build();

        Course created = courseService.createCourse(course);

        assertThat(created.getId()).isNotNull();
        assertThat(created.getTitle()).isEqualTo("Java Basics");
    }

    @Test
    void testCreateCourseWithModules() {
        Course course = Course.builder()
            .title("Hibernate Course")
            .category(category)
            .teacher(teacher)
            .build();

        Course createdCourse = courseService.createCourse(course);

        Module module1 = Module.builder()
            .course(createdCourse)
            .title("Module 1")
            .orderIndex(1)
            .build();
        moduleRepository.save(module1);

        Module module2 = Module.builder()
            .course(createdCourse)
            .title("Module 2")
            .orderIndex(2)
            .build();
        moduleRepository.save(module2);

        Course found = courseService.getCourseByIdWithModules(createdCourse.getId());
        assertThat(found.getModules()).hasSize(2);
    }

    @Test
    void testUpdateCourse() {
        Course course = Course.builder()
            .title("Original Title")
            .category(category)
            .teacher(teacher)
            .build();
        Course created = courseService.createCourse(course);

        Course updated = Course.builder()
            .title("Updated Title")
            .build();
        Course result = courseService.updateCourse(created.getId(), updated);

        assertThat(result.getTitle()).isEqualTo("Updated Title");
    }

    @Test
    void testDeleteCourse() {
        Course course = Course.builder()
            .title("Course to Delete")
            .category(category)
            .teacher(teacher)
            .build();
        Course created = courseService.createCourse(course);

        courseService.deleteCourse(created.getId());

        assertThat(courseRepository.existsById(created.getId())).isFalse();
    }
}

