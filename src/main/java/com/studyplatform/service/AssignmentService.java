package com.studyplatform.service;

import com.studyplatform.entity.Assignment;
import com.studyplatform.exception.EntityNotFoundException;
import com.studyplatform.repository.AssignmentRepository;
import com.studyplatform.repository.LessonRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class AssignmentService {

    private final AssignmentRepository assignmentRepository;
    private final LessonRepository lessonRepository;

    @Transactional
    public Assignment createAssignment(Long lessonId, Assignment assignment) {
        if (!lessonRepository.existsById(lessonId)) {
            throw new EntityNotFoundException("Lesson with id " + lessonId + " not found");
        }
        assignment.setLesson(lessonRepository.getReferenceById(lessonId));
        return assignmentRepository.save(assignment);
    }

    @Transactional
    public Assignment updateAssignment(Long id, Assignment updatedAssignment) {
        Assignment assignment = getAssignmentById(id);
        if (updatedAssignment.getTitle() != null) {
            assignment.setTitle(updatedAssignment.getTitle());
        }
        if (updatedAssignment.getDescription() != null) {
            assignment.setDescription(updatedAssignment.getDescription());
        }
        if (updatedAssignment.getDueDate() != null) {
            assignment.setDueDate(updatedAssignment.getDueDate());
        }
        if (updatedAssignment.getMaxScore() != null) {
            assignment.setMaxScore(updatedAssignment.getMaxScore());
        }
        return assignmentRepository.save(assignment);
    }

    public Assignment getAssignmentById(Long id) {
        return assignmentRepository.findById(id)
            .orElseThrow(() -> new EntityNotFoundException("Assignment with id " + id + " not found"));
    }

    public List<Assignment> getAssignmentsByLesson(Long lessonId) {
        return assignmentRepository.findByLessonId(lessonId);
    }

    public List<Assignment> getAssignmentsByCourse(Long courseId) {
        return assignmentRepository.findByCourseId(courseId);
    }

    @Transactional
    public void deleteAssignment(Long id) {
        if (!assignmentRepository.existsById(id)) {
            throw new EntityNotFoundException("Assignment with id " + id + " not found");
        }
        assignmentRepository.deleteById(id);
    }
}

