package com.studyplatform.service;

import com.studyplatform.entity.Quiz;
import com.studyplatform.exception.EntityNotFoundException;
import com.studyplatform.repository.QuizRepository;
import com.studyplatform.repository.ModuleRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class QuizService {

    private final QuizRepository quizRepository;
    private final ModuleRepository moduleRepository;

    @Transactional
    public Quiz createQuiz(Long moduleId, Quiz quiz) {
        if (!moduleRepository.existsById(moduleId)) {
            throw new EntityNotFoundException("Module with id " + moduleId + " not found");
        }
        if (quizRepository.findByModuleId(moduleId).isPresent()) {
            throw new IllegalArgumentException("Quiz already exists for this module");
        }
        quiz.setModule(moduleRepository.getReferenceById(moduleId));
        return quizRepository.save(quiz);
    }

    @Transactional
    public Quiz updateQuiz(Long id, Quiz updatedQuiz) {
        Quiz quiz = getQuizById(id);
        if (updatedQuiz.getTitle() != null) {
            quiz.setTitle(updatedQuiz.getTitle());
        }
        if (updatedQuiz.getDescription() != null) {
            quiz.setDescription(updatedQuiz.getDescription());
        }
        if (updatedQuiz.getTimeLimit() != null) {
            quiz.setTimeLimit(updatedQuiz.getTimeLimit());
        }
        return quizRepository.save(quiz);
    }

    public Quiz getQuizById(Long id) {
        return quizRepository.findById(id)
            .orElseThrow(() -> new EntityNotFoundException("Quiz with id " + id + " not found"));
    }

    public Optional<Quiz> getQuizByModuleId(Long moduleId) {
        return quizRepository.findByModuleIdWithQuestions(moduleId);
    }
}

