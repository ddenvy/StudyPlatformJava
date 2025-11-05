package com.studyplatform.controller;

import com.studyplatform.dto.QuizDTO;
import com.studyplatform.entity.Quiz;
import com.studyplatform.service.QuizService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class QuizController {

    private final QuizService quizService;

    @PostMapping("/modules/{moduleId}/quiz")
    public ResponseEntity<QuizDTO> createQuiz(@PathVariable Long moduleId, @RequestBody Quiz quiz) {
        Quiz created = quizService.createQuiz(moduleId, quiz);
        return ResponseEntity.status(HttpStatus.CREATED).body(mapToDTO(created));
    }

    @GetMapping("/quizzes/{id}")
    public ResponseEntity<QuizDTO> getQuizById(@PathVariable Long id) {
        Quiz quiz = quizService.getQuizById(id);
        return ResponseEntity.ok(mapToDTO(quiz));
    }

    @GetMapping("/modules/{moduleId}/quiz")
    public ResponseEntity<QuizDTO> getQuizByModule(@PathVariable Long moduleId) {
        return quizService.getQuizByModuleId(moduleId)
            .map(this::mapToDTO)
            .map(ResponseEntity::ok)
            .orElse(ResponseEntity.notFound().build());
    }

    @PutMapping("/quizzes/{id}")
    public ResponseEntity<QuizDTO> updateQuiz(@PathVariable Long id, @RequestBody Quiz quiz) {
        Quiz updated = quizService.updateQuiz(id, quiz);
        return ResponseEntity.ok(mapToDTO(updated));
    }

    private QuizDTO mapToDTO(Quiz quiz) {
        return QuizDTO.builder()
            .id(quiz.getId())
            .moduleId(quiz.getModule() != null ? quiz.getModule().getId() : null)
            .title(quiz.getTitle())
            .timeLimit(quiz.getTimeLimit())
            .description(quiz.getDescription())
            .build();
    }
}

