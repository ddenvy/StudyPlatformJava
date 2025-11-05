package com.studyplatform.controller;

import com.studyplatform.dto.QuizSubmissionDTO;
import com.studyplatform.dto.QuizSubmissionRequestDTO;
import com.studyplatform.service.QuizSubmissionService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class QuizSubmissionController {

    private final QuizSubmissionService quizSubmissionService;

    @PostMapping("/quizzes/{quizId}/submit")
    public ResponseEntity<QuizSubmissionDTO> submitQuiz(
            @PathVariable Long quizId,
            @RequestBody QuizSubmissionRequestDTO request) {
        var submission = quizSubmissionService.submitQuiz(
            quizId,
            request.getStudentId(),
            request.getSelectedAnswers()
        );
        return ResponseEntity.status(HttpStatus.CREATED).body(mapToDTO(submission));
    }

    @GetMapping("/users/{userId}/quiz-submissions")
    public ResponseEntity<List<QuizSubmissionDTO>> getQuizSubmissionsByStudent(@PathVariable Long userId) {
        List<QuizSubmissionDTO> submissions = quizSubmissionService.getQuizSubmissionsByStudent(userId).stream()
            .map(this::mapToDTO)
            .collect(Collectors.toList());
        return ResponseEntity.ok(submissions);
    }

    @GetMapping("/quizzes/{quizId}/submissions")
    public ResponseEntity<List<QuizSubmissionDTO>> getQuizSubmissionsByQuiz(@PathVariable Long quizId) {
        List<QuizSubmissionDTO> submissions = quizSubmissionService.getQuizSubmissionsByQuiz(quizId).stream()
            .map(this::mapToDTO)
            .collect(Collectors.toList());
        return ResponseEntity.ok(submissions);
    }

    private QuizSubmissionDTO mapToDTO(com.studyplatform.entity.QuizSubmission submission) {
        return QuizSubmissionDTO.builder()
            .id(submission.getId())
            .quizId(submission.getQuiz() != null ? submission.getQuiz().getId() : null)
            .studentId(submission.getStudent() != null ? submission.getStudent().getId() : null)
            .studentName(submission.getStudent() != null ? submission.getStudent().getName() : null)
            .score(submission.getScore())
            .percentage(submission.getPercentage())
            .takenAt(submission.getTakenAt())
            .build();
    }
}

