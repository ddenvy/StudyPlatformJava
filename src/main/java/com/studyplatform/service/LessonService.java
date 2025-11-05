package com.studyplatform.service;

import com.studyplatform.entity.Lesson;
import com.studyplatform.exception.EntityNotFoundException;
import com.studyplatform.repository.LessonRepository;
import com.studyplatform.repository.ModuleRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class LessonService {

    private final LessonRepository lessonRepository;
    private final ModuleRepository moduleRepository;

    @Transactional
    public Lesson createLesson(Long moduleId, Lesson lesson) {
        if (!moduleRepository.existsById(moduleId)) {
            throw new EntityNotFoundException("Module with id " + moduleId + " not found");
        }
        lesson.setModule(moduleRepository.getReferenceById(moduleId));
        return lessonRepository.save(lesson);
    }

    @Transactional
    public Lesson updateLesson(Long id, Lesson updatedLesson) {
        Lesson lesson = getLessonById(id);
        if (updatedLesson.getTitle() != null) {
            lesson.setTitle(updatedLesson.getTitle());
        }
        if (updatedLesson.getContent() != null) {
            lesson.setContent(updatedLesson.getContent());
        }
        if (updatedLesson.getVideoUrl() != null) {
            lesson.setVideoUrl(updatedLesson.getVideoUrl());
        }
        if (updatedLesson.getOrderIndex() != null) {
            lesson.setOrderIndex(updatedLesson.getOrderIndex());
        }
        return lessonRepository.save(lesson);
    }

    public Lesson getLessonById(Long id) {
        return lessonRepository.findById(id)
            .orElseThrow(() -> new EntityNotFoundException("Lesson with id " + id + " not found"));
    }

    public List<Lesson> getLessonsByModuleId(Long moduleId) {
        return lessonRepository.findByModuleIdWithAssignments(moduleId);
    }

    @Transactional
    public void deleteLesson(Long id) {
        if (!lessonRepository.existsById(id)) {
            throw new EntityNotFoundException("Lesson with id " + id + " not found");
        }
        lessonRepository.deleteById(id);
    }
}

