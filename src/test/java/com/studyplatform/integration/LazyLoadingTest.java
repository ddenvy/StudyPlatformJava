package com.studyplatform.integration;

import com.studyplatform.entity.Category;
import com.studyplatform.entity.Course;
import com.studyplatform.entity.Module;
import com.studyplatform.entity.User;
import com.studyplatform.repository.CategoryRepository;
import com.studyplatform.repository.CourseRepository;
import com.studyplatform.repository.ModuleRepository;
import com.studyplatform.repository.UserRepository;
import org.hibernate.LazyInitializationException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.test.context.ActiveProfiles;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@DataJpaTest
@ActiveProfiles("test")
class LazyLoadingTest {

    @Autowired
    private CourseRepository courseRepository;

    @Autowired
    private CategoryRepository categoryRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private ModuleRepository moduleRepository;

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

        Module module1 = Module.builder()
            .course(course)
            .title("Module 1")
            .orderIndex(1)
            .build();
        moduleRepository.save(module1);

        Module module2 = Module.builder()
            .course(course)
            .title("Module 2")
            .orderIndex(2)
            .build();
        moduleRepository.save(module2);
    }

    @Test
    void testLazyLoadingException() {
        Course foundCourse = courseRepository.findById(course.getId()).orElseThrow();

        assertThatThrownBy(() -> {
            List<Module> modules = foundCourse.getModules();
            modules.size();
        }).isInstanceOf(LazyInitializationException.class);
    }

    @Test
    void testLazyLoadingWithJoinFetch() {
        Course foundCourse = courseRepository.findByIdWithModules(course.getId()).orElseThrow();

        List<Module> modules = foundCourse.getModules();
        assertThat(modules).hasSize(2);
        assertThat(modules.get(0).getTitle()).isEqualTo("Module 1");
    }
}

