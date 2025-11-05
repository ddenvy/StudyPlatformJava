package com.studyplatform.controller;

import com.studyplatform.dto.QuestionDTO;
import com.studyplatform.entity.Question;
import com.studyplatform.service.QuestionService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class QuestionController {

    private final QuestionService questionService;

    @PostMapping("/quizzes/{quizId}/questions")
    public ResponseEntity<QuestionDTO> createQuestion(@PathVariable Long quizId, @RequestBody Question question) {
        Question created = questionService.createQuestion(quizId, question);
        return ResponseEntity.status(HttpStatus.CREATED).body(mapToDTO(created));
    }

    @GetMapping("/quizzes/{quizId}/questions")
    public ResponseEntity<List<QuestionDTO>> getQuestionsByQuiz(@PathVariable Long quizId) {
        List<QuestionDTO> questions = questionService.getQuestionsByQuizId(quizId).stream()
            .map(this::mapToDTO)
            .collect(Collectors.toList());
        return ResponseEntity.ok(questions);
    }

    @PutMapping("/questions/{id}")
    public ResponseEntity<QuestionDTO> updateQuestion(@PathVariable Long id, @RequestBody Question question) {
        Question updated = questionService.updateQuestion(id, question);
        return ResponseEntity.ok(mapToDTO(updated));
    }

    @DeleteMapping("/questions/{id}")
    public ResponseEntity<Void> deleteQuestion(@PathVariable Long id) {
        questionService.deleteQuestion(id);
        return ResponseEntity.noContent().build();
    }

    private QuestionDTO mapToDTO(Question question) {
        return QuestionDTO.builder()
            .id(question.getId())
            .quizId(question.getQuiz() != null ? question.getQuiz().getId() : null)
            .text(question.getText())
            .type(question.getType().name())
            .orderIndex(question.getOrderIndex())
            .build();
    }
}

