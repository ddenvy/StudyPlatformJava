package com.studyplatform.service;

import com.studyplatform.entity.Question;
import com.studyplatform.exception.EntityNotFoundException;
import com.studyplatform.repository.QuestionRepository;
import com.studyplatform.repository.QuizRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class QuestionService {

    private final QuestionRepository questionRepository;
    private final QuizRepository quizRepository;

    @Transactional
    public Question createQuestion(Long quizId, Question question) {
        if (!quizRepository.existsById(quizId)) {
            throw new EntityNotFoundException("Quiz with id " + quizId + " not found");
        }
        question.setQuiz(quizRepository.getReferenceById(quizId));
        return questionRepository.save(question);
    }

    @Transactional
    public Question updateQuestion(Long id, Question updatedQuestion) {
        Question question = getQuestionById(id);
        if (updatedQuestion.getText() != null) {
            question.setText(updatedQuestion.getText());
        }
        if (updatedQuestion.getType() != null) {
            question.setType(updatedQuestion.getType());
        }
        if (updatedQuestion.getOrderIndex() != null) {
            question.setOrderIndex(updatedQuestion.getOrderIndex());
        }
        return questionRepository.save(question);
    }

    public Question getQuestionById(Long id) {
        return questionRepository.findById(id)
            .orElseThrow(() -> new EntityNotFoundException("Question with id " + id + " not found"));
    }

    public List<Question> getQuestionsByQuizId(Long quizId) {
        return questionRepository.findByQuizIdWithAnswerOptions(quizId);
    }

    @Transactional
    public void deleteQuestion(Long id) {
        if (!questionRepository.existsById(id)) {
            throw new EntityNotFoundException("Question with id " + id + " not found");
        }
        questionRepository.deleteById(id);
    }
}

