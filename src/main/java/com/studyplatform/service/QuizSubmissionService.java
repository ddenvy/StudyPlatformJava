package com.studyplatform.service;

import com.studyplatform.entity.*;
import com.studyplatform.exception.EntityNotFoundException;
import com.studyplatform.repository.QuizSubmissionRepository;
import com.studyplatform.repository.QuizRepository;
import com.studyplatform.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class QuizSubmissionService {

    private final QuizSubmissionRepository quizSubmissionRepository;
    private final QuizRepository quizRepository;
    private final UserRepository userRepository;

    @Transactional
    public QuizSubmission submitQuiz(Long quizId, Long studentId, Map<Long, List<Long>> selectedAnswers) {
        User student = userRepository.findById(studentId)
            .orElseThrow(() -> new EntityNotFoundException("Student with id " + studentId + " not found"));
        
        if (student.getRole() != User.UserRole.STUDENT) {
            throw new IllegalArgumentException("User must be a student");
        }

        Quiz quiz = quizRepository.findById(quizId)
            .orElseThrow(() -> new EntityNotFoundException("Quiz with id " + quizId + " not found"));
        
        quiz.getQuestions().size();

        int score = calculateScore(quiz, selectedAnswers);
        double percentage = calculatePercentage(quiz, score);

        QuizSubmission submission = QuizSubmission.builder()
            .quiz(quiz)
            .student(student)
            .score(score)
            .percentage(percentage)
            .build();

        return quizSubmissionRepository.save(submission);
    }

    private int calculateScore(Quiz quiz, Map<Long, List<Long>> selectedAnswers) {
        int correctAnswers = 0;
        int totalQuestions = quiz.getQuestions().size();

        for (Question question : quiz.getQuestions()) {
            List<Long> selected = selectedAnswers.getOrDefault(question.getId(), List.of());
            List<Long> correctOptionIds = question.getAnswerOptions().stream()
                .filter(AnswerOption::getIsCorrect)
                .map(AnswerOption::getId)
                .toList();

            boolean isCorrect = false;
            if (question.getType() == Question.QuestionType.SINGLE_CHOICE) {
                isCorrect = selected.size() == 1 && correctOptionIds.size() == 1 &&
                    selected.get(0).equals(correctOptionIds.get(0));
            } else {
                isCorrect = selected.size() == correctOptionIds.size() &&
                    selected.containsAll(correctOptionIds) && correctOptionIds.containsAll(selected);
            }

            if (isCorrect) {
                correctAnswers++;
            }
        }

        return correctAnswers;
    }

    private double calculatePercentage(Quiz quiz, int score) {
        int totalQuestions = quiz.getQuestions().size();
        if (totalQuestions == 0) {
            return 0.0;
        }
        return (double) score * 100 / totalQuestions;
    }

    public List<QuizSubmission> getQuizSubmissionsByStudent(Long studentId) {
        return quizSubmissionRepository.findByStudent_Id(studentId);
    }

    public List<QuizSubmission> getQuizSubmissionsByQuiz(Long quizId) {
        return quizSubmissionRepository.findByQuizIdWithStudents(quizId);
    }
}

