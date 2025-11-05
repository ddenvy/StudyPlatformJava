package com.studyplatform.config;

import com.studyplatform.entity.AnswerOption;
import com.studyplatform.entity.Assignment;
import com.studyplatform.entity.Category;
import com.studyplatform.entity.Course;
import com.studyplatform.entity.Lesson;
import com.studyplatform.entity.Module;
import com.studyplatform.entity.Question;
import com.studyplatform.entity.Quiz;
import com.studyplatform.entity.Tag;
import com.studyplatform.entity.User;
import com.studyplatform.repository.AnswerOptionRepository;
import com.studyplatform.repository.AssignmentRepository;
import com.studyplatform.repository.CategoryRepository;
import com.studyplatform.repository.CourseRepository;
import com.studyplatform.repository.LessonRepository;
import com.studyplatform.repository.ModuleRepository;
import com.studyplatform.repository.QuestionRepository;
import com.studyplatform.repository.QuizRepository;
import com.studyplatform.repository.TagRepository;
import com.studyplatform.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;

@Component
@RequiredArgsConstructor
@Slf4j
@Profile("!test")
public class DataInitializer implements CommandLineRunner {

    private final UserRepository userRepository;
    private final CategoryRepository categoryRepository;
    private final CourseRepository courseRepository;
    private final TagRepository tagRepository;
    private final ModuleRepository moduleRepository;
    private final LessonRepository lessonRepository;
    private final AssignmentRepository assignmentRepository;
    private final QuizRepository quizRepository;
    private final QuestionRepository questionRepository;
    private final AnswerOptionRepository answerOptionRepository;

    @Override
    @Transactional
    public void run(String... args) {
        log.info("Initializing test data...");

        Category programmingCategory = createCategory("Программирование");
        Category databaseCategory = createCategory("Базы данных");

        Tag javaTag = createTag("Java");
        Tag hibernateTag = createTag("Hibernate");
        Tag springTag = createTag("Spring");
        Tag jpaTag = createTag("JPA");

        User teacher = createUser("Иван Преподаватель", "teacher@example.com", User.UserRole.TEACHER);
        User student1 = createUser("Анна Студент", "student1@example.com", User.UserRole.STUDENT);
        User student2 = createUser("Петр Студент", "student2@example.com", User.UserRole.STUDENT);

        Course hibernateCourse = createCourse(
            "Основы Hibernate и JPA",
            "Изучение ORM-фреймворка Hibernate и JPA для работы с базами данных",
            programmingCategory,
            teacher,
            40,
            LocalDate.now()
        );

        hibernateCourse.getTags().addAll(Arrays.asList(javaTag, hibernateTag, jpaTag));
        courseRepository.save(hibernateCourse);

        Module module1 = createModule(hibernateCourse, "Введение в Hibernate", 1,
            "Базовые концепции ORM и настройка Hibernate");
        Module module2 = createModule(hibernateCourse, "Маппинг сущностей", 2,
            "Аннотации JPA и маппинг классов на таблицы");

        Lesson lesson1 = createLesson(module1, "Что такое ORM", 1,
            "ORM (Object-Relational Mapping) - это технология программирования...",
            "https://example.com/video1");
        Lesson lesson2 = createLesson(module1, "Настройка Hibernate", 2,
            "Для начала работы с Hibernate необходимо настроить...",
            "https://example.com/video2");
        Lesson lesson3 = createLesson(module2, "Аннотации @Entity и @Table", 1,
            "Основные аннотации для описания сущностей...",
            null);

        Assignment assignment1 = createAssignment(lesson1, "Практическое задание 1",
            "Настройте Hibernate в вашем проекте и создайте первую сущность",
            LocalDateTime.now().plusDays(7), 100);
        Assignment assignment2 = createAssignment(lesson3, "Практическое задание 2",
            "Создайте модель данных с различными типами связей",
            LocalDateTime.now().plusDays(14), 100);

        Quiz quiz1 = createQuiz(module1, "Тест по модулю 1", 30,
            "Проверка знаний по основам Hibernate");
        createQuestion(quiz1, "Что такое ORM?", Question.QuestionType.SINGLE_CHOICE, 1,
            Arrays.asList(
                createAnswerOption(null, "Object-Relational Mapping", true, 1),
                createAnswerOption(null, "Object-Relational Model", false, 2),
                createAnswerOption(null, "Object-Remote Mapping", false, 3)
            ));
        createQuestion(quiz1, "Какие аннотации используются для маппинга?", Question.QuestionType.MULTIPLE_CHOICE, 2,
            Arrays.asList(
                createAnswerOption(null, "@Entity", true, 1),
                createAnswerOption(null, "@Table", true, 2),
                createAnswerOption(null, "@Service", false, 3),
                createAnswerOption(null, "@Id", true, 4)
            ));

        log.info("Test data initialized successfully!");
        log.info("Created:");
        log.info("- Categories: {}", categoryRepository.count());
        log.info("- Users: {}", userRepository.count());
        log.info("- Courses: {}", courseRepository.count());
        log.info("- Modules: {}", moduleRepository.count());
        log.info("- Lessons: {}", lessonRepository.count());
        log.info("- Assignments: {}", assignmentRepository.count());
        log.info("- Quizzes: {}", quizRepository.count());
    }

    private Category createCategory(String name) {
        Category category = Category.builder().name(name).build();
        return categoryRepository.save(category);
    }

    private Tag createTag(String name) {
        Tag tag = Tag.builder().name(name).build();
        return tagRepository.save(tag);
    }

    private User createUser(String name, String email, User.UserRole role) {
        User user = User.builder()
            .name(name)
            .email(email)
            .role(role)
            .build();
        return userRepository.save(user);
    }

    private Course createCourse(String title, String description, Category category,
                                User teacher, Integer duration, LocalDate startDate) {
        Course course = Course.builder()
            .title(title)
            .description(description)
            .category(category)
            .teacher(teacher)
            .duration(duration)
            .startDate(startDate)
            .build();
        return courseRepository.save(course);
    }

    private Module createModule(Course course, String title, Integer orderIndex, String description) {
        Module module = Module.builder()
            .course(course)
            .title(title)
            .orderIndex(orderIndex)
            .description(description)
            .build();
        return moduleRepository.save(module);
    }

    private Lesson createLesson(Module module, String title, Integer orderIndex,
                                String content, String videoUrl) {
        Lesson lesson = Lesson.builder()
            .module(module)
            .title(title)
            .orderIndex(orderIndex)
            .content(content)
            .videoUrl(videoUrl)
            .build();
        return lessonRepository.save(lesson);
    }

    private Assignment createAssignment(Lesson lesson, String title, String description,
                                        LocalDateTime dueDate, Integer maxScore) {
        Assignment assignment = Assignment.builder()
            .lesson(lesson)
            .title(title)
            .description(description)
            .dueDate(dueDate)
            .maxScore(maxScore)
            .build();
        return assignmentRepository.save(assignment);
    }

    private Quiz createQuiz(Module module, String title, Integer timeLimit, String description) {
        Quiz quiz = Quiz.builder()
            .module(module)
            .title(title)
            .timeLimit(timeLimit)
            .description(description)
            .build();
        return quizRepository.save(quiz);
    }

    private Question createQuestion(Quiz quiz, String text, Question.QuestionType type,
                                     Integer orderIndex, List<AnswerOption> options) {
        Question question = Question.builder()
            .quiz(quiz)
            .text(text)
            .type(type)
            .orderIndex(orderIndex)
            .build();
        question = questionRepository.save(question);

        for (AnswerOption option : options) {
            option.setQuestion(question);
            answerOptionRepository.save(option);
        }

        return question;
    }

    private AnswerOption createAnswerOption(Question question, String text, Boolean isCorrect, Integer orderIndex) {
        return AnswerOption.builder()
            .question(question)
            .text(text)
            .isCorrect(isCorrect)
            .orderIndex(orderIndex)
            .build();
    }
}

