package com.studyplatform.service;

import com.studyplatform.entity.Course;
import com.studyplatform.entity.User;
import com.studyplatform.exception.EntityNotFoundException;
import com.studyplatform.repository.CourseRepository;
import com.studyplatform.repository.CategoryRepository;
import com.studyplatform.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class CourseService {

    private final CourseRepository courseRepository;
    private final CategoryRepository categoryRepository;
    private final UserRepository userRepository;

    @Transactional
    public Course createCourse(Course course) {
        if (course.getCategory() != null && course.getCategory().getId() != null) {
            course.setCategory(categoryRepository.findById(course.getCategory().getId())
                .orElseThrow(() -> new EntityNotFoundException("Category not found")));
        }
        if (course.getTeacher() != null && course.getTeacher().getId() != null) {
            User teacher = userRepository.findById(course.getTeacher().getId())
                .orElseThrow(() -> new EntityNotFoundException("Teacher not found"));
            if (teacher.getRole() != User.UserRole.TEACHER && teacher.getRole() != User.UserRole.ADMIN) {
                throw new IllegalArgumentException("User must be a teacher or admin");
            }
            course.setTeacher(teacher);
        }
        return courseRepository.save(course);
    }

    @Transactional
    public Course updateCourse(Long id, Course updatedCourse) {
        Course course = getCourseById(id);
        if (updatedCourse.getTitle() != null) {
            course.setTitle(updatedCourse.getTitle());
        }
        if (updatedCourse.getDescription() != null) {
            course.setDescription(updatedCourse.getDescription());
        }
        if (updatedCourse.getCategory() != null && updatedCourse.getCategory().getId() != null) {
            course.setCategory(categoryRepository.findById(updatedCourse.getCategory().getId())
                .orElseThrow(() -> new EntityNotFoundException("Category not found")));
        }
        if (updatedCourse.getDuration() != null) {
            course.setDuration(updatedCourse.getDuration());
        }
        if (updatedCourse.getStartDate() != null) {
            course.setStartDate(updatedCourse.getStartDate());
        }
        return courseRepository.save(course);
    }

    public Course getCourseById(Long id) {
        return courseRepository.findById(id)
            .orElseThrow(() -> new EntityNotFoundException("Course with id " + id + " not found"));
    }

    public Course getCourseByIdWithModules(Long id) {
        return courseRepository.findByIdWithModules(id)
            .orElseThrow(() -> new EntityNotFoundException("Course with id " + id + " not found"));
    }

    public List<Course> getAllCourses() {
        return courseRepository.findAll();
    }

    public List<Course> getCoursesByCategory(Long categoryId) {
        return courseRepository.findByCategoryId(categoryId);
    }

    public List<Course> getCoursesByTeacher(Long teacherId) {
        return courseRepository.findByTeacherId(teacherId);
    }

    @Transactional
    public void deleteCourse(Long id) {
        if (!courseRepository.existsById(id)) {
            throw new EntityNotFoundException("Course with id " + id + " not found");
        }
        courseRepository.deleteById(id);
    }
}

