package com.studyplatform.controller;

import com.studyplatform.dto.LessonDTO;
import com.studyplatform.entity.Lesson;
import com.studyplatform.service.LessonService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class LessonController {

    private final LessonService lessonService;

    @PostMapping("/modules/{moduleId}/lessons")
    public ResponseEntity<LessonDTO> createLesson(@PathVariable Long moduleId, @RequestBody Lesson lesson) {
        Lesson created = lessonService.createLesson(moduleId, lesson);
        return ResponseEntity.status(HttpStatus.CREATED).body(mapToDTO(created));
    }

    @GetMapping("/modules/{moduleId}/lessons")
    public ResponseEntity<List<LessonDTO>> getLessonsByModule(@PathVariable Long moduleId) {
        List<LessonDTO> lessons = lessonService.getLessonsByModuleId(moduleId).stream()
            .map(this::mapToDTO)
            .collect(Collectors.toList());
        return ResponseEntity.ok(lessons);
    }

    @PutMapping("/lessons/{id}")
    public ResponseEntity<LessonDTO> updateLesson(@PathVariable Long id, @RequestBody Lesson lesson) {
        Lesson updated = lessonService.updateLesson(id, lesson);
        return ResponseEntity.ok(mapToDTO(updated));
    }

    @DeleteMapping("/lessons/{id}")
    public ResponseEntity<Void> deleteLesson(@PathVariable Long id) {
        lessonService.deleteLesson(id);
        return ResponseEntity.noContent().build();
    }

    private LessonDTO mapToDTO(Lesson lesson) {
        return LessonDTO.builder()
            .id(lesson.getId())
            .moduleId(lesson.getModule() != null ? lesson.getModule().getId() : null)
            .title(lesson.getTitle())
            .content(lesson.getContent())
            .videoUrl(lesson.getVideoUrl())
            .orderIndex(lesson.getOrderIndex())
            .build();
    }
}

