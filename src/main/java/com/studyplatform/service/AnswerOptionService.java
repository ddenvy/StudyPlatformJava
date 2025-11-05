package com.studyplatform.service;

import com.studyplatform.entity.AnswerOption;
import com.studyplatform.exception.EntityNotFoundException;
import com.studyplatform.repository.AnswerOptionRepository;
import com.studyplatform.repository.QuestionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class AnswerOptionService {

    private final AnswerOptionRepository answerOptionRepository;
    private final QuestionRepository questionRepository;

    @Transactional
    public AnswerOption createAnswerOption(Long questionId, AnswerOption answerOption) {
        if (!questionRepository.existsById(questionId)) {
            throw new EntityNotFoundException("Question with id " + questionId + " not found");
        }
        answerOption.setQuestion(questionRepository.getReferenceById(questionId));
        return answerOptionRepository.save(answerOption);
    }

    @Transactional
    public AnswerOption updateAnswerOption(Long id, AnswerOption updatedAnswerOption) {
        AnswerOption answerOption = getAnswerOptionById(id);
        if (updatedAnswerOption.getText() != null) {
            answerOption.setText(updatedAnswerOption.getText());
        }
        if (updatedAnswerOption.getIsCorrect() != null) {
            answerOption.setIsCorrect(updatedAnswerOption.getIsCorrect());
        }
        if (updatedAnswerOption.getOrderIndex() != null) {
            answerOption.setOrderIndex(updatedAnswerOption.getOrderIndex());
        }
        return answerOptionRepository.save(answerOption);
    }

    public AnswerOption getAnswerOptionById(Long id) {
        return answerOptionRepository.findById(id)
            .orElseThrow(() -> new EntityNotFoundException("AnswerOption with id " + id + " not found"));
    }
}

